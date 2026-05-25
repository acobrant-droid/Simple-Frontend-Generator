package com.ccyv1.ccy_ai.config;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
@Configuration
public class DesignRagConfig {

    private final EmbeddingModel embeddingModel;

    @Value("${qdrant.host:localhost}")
    private String qdrantHost;

    @Value("${qdrant.port:6333}")
    private int qdrantPort;

    @Value("${qdrant.collection-name:design-md}")
    private String collectionName;

    @Value("${rag.index.vector-dim:1024}")
    private int vectorDim;

    @Value("${rag.index.batch-size:10}")
    private int batchSize;

    @Value("${rag.index.max-embed-text-length:3000}")
    private int maxEmbedTextLength;

    @Value("${rag.index.timeout-millis:60000}")
    private int indexTimeoutMillis;

    public DesignRagConfig(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @PostConstruct
    public void initDesignIndex() {
        String baseUrl = "http://" + qdrantHost + ":" + qdrantPort;
        try {
            if (collectionExists(baseUrl)) {
                log.info("[RAG] Qdrant collection '{}' 已存在，跳过初始化", collectionName);
                return;
            }

            createCollection(baseUrl);

            Resource[] resources = new PathMatchingResourcePatternResolver()
                    .getResources("classpath:design-md/*.md");
            if (resources.length == 0) {
                log.warn("[RAG] 未找到 DESIGN.md 文件");
                return;
            }

            int total = resources.length;
            for (int i = 0; i < total; i += batchSize) {
                JSONObject body = new JSONObject();
                JSONArray points = new JSONArray();
                int end = Math.min(i + batchSize, total);

                for (int j = i; j < end; j++) {
                    Resource resource = resources[j];
                    String name = resource.getFilename().replace(".md", "");
                    String fullContent = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    String textToEmbed = fullContent.length() > maxEmbedTextLength ? fullContent.substring(0, maxEmbedTextLength) : fullContent;

                    Embedding embedding = embeddingModel.embed(textToEmbed).content();

                    JSONObject point = new JSONObject();
                    point.set("id", UUID.randomUUID().toString());
                    point.set("vector", embedding.vectorAsList());

                    JSONObject payload = new JSONObject();
                    payload.set("name", name);
                    payload.set("content", fullContent);
                    point.set("payload", payload);
                    points.add(point);
                }

                body.set("points", points);
                HttpResponse resp = HttpRequest.put(baseUrl + "/collections/" + collectionName + "/points?wait=true")
                        .body(body.toString())
                        .timeout(indexTimeoutMillis)
                        .execute();
                if (!resp.isOk()) {
                    log.warn("[RAG] Qdrant 写入批次失败: {}", resp.body());
                }
                log.info("[RAG] 索引进度: {}/{}", end, total);
            }

            log.info("[RAG] 设计索引构建完成，共{}个文档", total);
        } catch (Exception e) {
            log.error("[RAG] 设计索引构建失败: {}", e.getMessage());
        }
    }

    private boolean collectionExists(String baseUrl) {
        try (HttpResponse resp = HttpRequest.get(baseUrl + "/collections/" + collectionName).execute()) {
            return resp.isOk();
        } catch (Exception e) {
            return false;
        }
    }

    private void createCollection(String baseUrl) {
        JSONObject body = new JSONObject();
        JSONObject vectors = new JSONObject();
        vectors.set("size", vectorDim);
        vectors.set("distance", "Cosine");
        body.set("vectors", vectors);

        HttpResponse resp = HttpRequest.put(baseUrl + "/collections/" + collectionName)
                .body(body.toString())
                .execute();
        if (resp.isOk()) {
            log.info("[RAG] Qdrant collection '{}' 创建成功", collectionName);
        } else {
            log.warn("[RAG] 创建 Qdrant collection 返回: {}", resp.body());
        }
    }
}
