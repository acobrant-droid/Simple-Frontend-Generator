package com.ccyv1.ccy_ai.core.design;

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
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
public class DesignRetriever {

    private final EmbeddingModel embeddingModel;
    private final Set<String> brandNames = new HashSet<>();

    @Value("${rag.retrieval.top-k:2}")
    private int topK;

    @Value("${rag.retrieval.min-score:0.5}")
    private double minScore;

    @Value("${rag.retrieval.timeout-millis:10000}")
    private int retrievalTimeoutMillis;

    @Value("${rag.design.max-brief-chars:500}")
    private int maxBriefChars;

    @Value("${qdrant.host:localhost}")
    private String qdrantHost;

    @Value("${qdrant.port:6333}")
    private int qdrantPort;

    public DesignRetriever(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @PostConstruct
    void loadBrandNames() {
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver()
                    .getResources("classpath:design-md/*.md");
            for (Resource r : resources) {
                String filename = r.getFilename();
                if (filename != null) {
                    brandNames.add(filename.replace(".md", "").toLowerCase());
                }
            }
        } catch (Exception e) {
            log.warn("[RAG] 加载品牌名列表失败: {}", e.getMessage());
        }
    }

    public String search(String userQuery) {
        try {
            String baseUrl = "http://" + qdrantHost + ":" + qdrantPort;

            ScoredDesign explicitDesign = findExplicitMention(userQuery);

            Embedding queryEmbedding = embeddingModel.embed(userQuery).content();

            JSONObject body = new JSONObject();
            body.set("vector", queryEmbedding.vectorAsList());
            body.set("limit", topK);
            body.set("with_payload", true);

            HttpResponse resp = HttpRequest.post(baseUrl + "/collections/design-md/points/search")
                    .body(body.toString())
                    .timeout(retrievalTimeoutMillis)
                    .execute();

            if (!resp.isOk()) {
                log.warn("[RAG] Qdrant 搜索失败: {}", resp.body());
                if (explicitDesign != null) {
                    return formatDesignReference(List.of(explicitDesign));
                }
                return "";
            }

            JSONObject result = JSONUtil.parseObj(resp.body());
            JSONArray points = result.getJSONArray("result");
            List<ScoredDesign> designs = new ArrayList<>();

            if (explicitDesign != null) {
                designs.add(explicitDesign);
            }

            if (points != null && !points.isEmpty()) {
                for (int i = 0; i < points.size(); i++) {
                    JSONObject point = points.getJSONObject(i);
                    double score = point.getDouble("score", 0D);
                    if (score < minScore) {
                        continue;
                    }
                    JSONObject payload = point.getJSONObject("payload");
                    if (payload == null) {
                        continue;
                    }
                    String name = payload.getStr("name", "unknown");
                    if (explicitDesign != null && name.equalsIgnoreCase(explicitDesign.name())) {
                        continue;
                    }
                    designs.add(new ScoredDesign(
                            name,
                            payload.getStr("content", ""),
                            score));
                }
            }

            if (designs.isEmpty()) {
                log.info("[RAG] 未找到匹配的设计参考");
                return "";
            }

            log.info("[RAG] 匹配 {} 个设计: {}",
                    designs.size(),
                    designs.stream().map(d -> d.name() + "(" + String.format("%.0f%%", d.score() * 100) + ")")
                            .toList());
            return formatDesignReference(designs);
        } catch (Exception e) {
            log.error("[RAG] 设计检索异常: {}", e.getMessage());
            return "";
        }
    }

    private ScoredDesign findExplicitMention(String query) {
        String lower = query.toLowerCase();
        for (String brand : brandNames) {
            if (lower.contains(brand)) {
                try {
                    Resource resource = new PathMatchingResourcePatternResolver()
                            .getResource("classpath:design-md/" + brand + ".md");
                    if (resource.exists()) {
                        String content = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                        return new ScoredDesign(brand, content, 1.0);
                    }
                } catch (Exception e) {
                    log.warn("[RAG] 读取品牌设计文件失败: {}", brand);
                }
            }
        }
        return null;
    }

    private String formatDesignReference(List<ScoredDesign> designs) {
        StringBuilder sb = new StringBuilder("\n\n## 设计风格参考\n");
        sb.append("以下是从设计库中检索到的与你需求最匹配的设计规范，");
        sb.append("请在生成网站时参考这些设计的配色、字体和组件样式：\n");

        for (int i = 0; i < designs.size(); i++) {
            ScoredDesign d = designs.get(i);
            sb.append("\n### 设计").append(i + 1).append("：").append(d.name());
            sb.append(" [匹配度:").append(String.format("%.0f", d.score() * 100)).append("%]\n");
            sb.append(d.extractBrief(maxBriefChars));
        }

        sb.append("\n请综合参考以上设计规范，生成视觉统一、风格协调的页面。\n");
        return sb.toString();
    }

    private record ScoredDesign(String name, String content, double score) {
        String extractBrief(int maxChars) {
            StringBuilder brief = new StringBuilder();
            String[] lines = content.split("\n");
            boolean capture = false;
            for (String line : lines) {
                String t = line.trim();
                if (t.matches("^##\\s+(Color|色彩|Typography|字体|Visual Theme|视觉主题|Component|组件|Button|按钮|Card|卡片).*")) {
                    capture = true;
                } else if (t.startsWith("## ") && capture) {
                    capture = false;
                }
                if (capture) {
                    brief.append(line).append("\n");
                    if (brief.length() > maxChars) {
                        break;
                    }
                }
            }
            if (brief.isEmpty()) {
                int maxLines = Math.min(12, lines.length);
                for (int i = 0; i < maxLines && brief.length() < maxChars; i++) {
                    brief.append(lines[i]).append("\n");
                }
            }
            if (brief.length() > maxChars) {
                brief.setLength(maxChars);
            }
            return brief.toString();
        }
    }
}
