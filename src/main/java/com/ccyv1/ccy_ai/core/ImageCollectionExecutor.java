package com.ccyv1.ccy_ai.core;

import cn.hutool.core.collection.CollUtil;
import com.ccyv1.ccy_ai.ai.ImageCollectionPlanService;
import com.ccyv1.ccy_ai.ai.model.ImageCollectionPlan;
import com.ccyv1.ccy_ai.ai.model.ImageResource;
import com.ccyv1.ccy_ai.ai.tools.ImageSearchTool;
import com.ccyv1.ccy_ai.ai.tools.MermaidDiagramTool;
import com.ccyv1.ccy_ai.ai.tools.UndrawIllustrationTool;
import com.ccyv1.ccy_ai.core.design.DesignRetriever;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class ImageCollectionExecutor {

    @Resource
    private ImageCollectionPlanService imageCollectionPlanService;

    @Resource
    private ImageSearchTool imageSearchTool;

    @Resource
    private UndrawIllustrationTool undrawIllustrationTool;

    @Resource
    private MermaidDiagramTool mermaidDiagramTool;

    @Resource
    private DesignRetriever designRetriever;

    @Value("${image.collection.max-per-category:10}")
    private int maxImagesPerCategory = 10;

    @Value("${image.collection.max-total:40}")
    private int maxTotalImages = 40;

    @Value("${image.collection.timeout-seconds:30}")
    private int collectionTimeoutSeconds = 30;

    public record CollectResult(Flux<String> statusStream, Mono<String> enhancedMono) {}

    public CollectResult collectAndEnhanceWithPlan(String originalPrompt) {
        CompletableFuture<String> enhancedFuture = new CompletableFuture<>();

        Flux<String> statusStream = Flux.<String>create(sink -> {
            try {
                sink.next("正在分析需求，生成图片收集计划...");

                ImageCollectionPlan plan = imageCollectionPlanService.planImageCollection(originalPrompt);
                if (plan == null) {
                    enhancedFuture.complete(originalPrompt);
                    sink.complete();
                    return;
                }

                int c = sizeOf(plan.getContentImageTasks());
                int illu = sizeOf(plan.getIllustrationTasks());
                int diag = sizeOf(plan.getDiagramTasks());
                sink.next(String.format("分析完成：已规划内容图%d张、插画%d张、架构图%d张", c, illu, diag));

                sink.next("正在检索相似设计方案...");
                String designRef = designRetriever.search(originalPrompt);
                sink.next("设计方案检索完成");

                sink.next("正在搜索素材图片...");
                List<ImageResource> allImages = collectImages(plan);
                sink.next(String.format("图片采集完成，共%d张", allImages.size()));

                String enhanced = buildEnhancedPrompt(originalPrompt, designRef, allImages);
                enhancedFuture.complete(enhanced);
                sink.next("正在生成代码，请稍候...");
                sink.complete();
            } catch (Exception e) {
                log.error("图片采集失败: {}", e.getMessage(), e);
                enhancedFuture.complete(originalPrompt);
                sink.complete();
            }
        }).subscribeOn(Schedulers.boundedElastic());

        return new CollectResult(statusStream, Mono.fromFuture(enhancedFuture));
    }

    public String collectAndEnhance(String originalPrompt) {
        try {
            List<ImageResource> allImages = collectImages(originalPrompt);
            if (CollUtil.isEmpty(allImages)) {
                return originalPrompt;
            }
            return buildEnhancedPrompt(originalPrompt, null, allImages);
        } catch (Exception e) {
            log.error("图片采集失败，使用原始提示词继续: {}", e.getMessage(), e);
            return originalPrompt;
        }
    }

    private List<ImageResource> collectImages(String originalPrompt) {
        ImageCollectionPlan plan = imageCollectionPlanService.planImageCollection(originalPrompt);
        if (plan == null) {
            log.warn("图片收集计划为空，跳过图片采集");
            return new ArrayList<>();
        }
        log.info("图片收集计划已生成: 内容图{}条, 插画{}条, 架构图{}条",
                sizeOf(plan.getContentImageTasks()),
                sizeOf(plan.getIllustrationTasks()),
                sizeOf(plan.getDiagramTasks()));
        return collectImages(plan);
    }

    private List<ImageResource> collectImages(ImageCollectionPlan plan) {
        CompletableFuture<List<ImageResource>> contentFuture = CompletableFuture.supplyAsync(() ->
                collectContentImages(plan));

        CompletableFuture<List<ImageResource>> illuFuture = CompletableFuture.supplyAsync(() ->
                collectIllustrations(plan));

        CompletableFuture<List<ImageResource>> diagramFuture = CompletableFuture.supplyAsync(() ->
                collectDiagrams(plan));

        CompletableFuture.allOf(contentFuture, illuFuture, diagramFuture)
                .orTimeout(collectionTimeoutSeconds, TimeUnit.SECONDS)
                .exceptionally(ex -> {
                    log.error("图片采集超时或异常: {}", ex.getMessage());
                    return null;
                })
                .join();

        List<ImageResource> allImages = new ArrayList<>();
        addIfPresent(allImages, contentFuture);
        addIfPresent(allImages, illuFuture);
        addIfPresent(allImages, diagramFuture);

        log.info("图片采集完成，共 {} 张", allImages.size());
        return allImages;
    }

    private List<ImageResource> collectContentImages(ImageCollectionPlan plan) {
        List<ImageResource> result = new ArrayList<>();
        if (CollUtil.isEmpty(plan.getContentImageTasks())) {
            return result;
        }
        for (ImageCollectionPlan.ImageSearchTask task : plan.getContentImageTasks()) {
            try {
                List<ImageResource> images = imageSearchTool.searchContentImages(task.query());
                if (images != null) {
                    result.addAll(images);
                }
            } catch (Exception e) {
                log.error("内容图片搜索失败 [{}]: {}", task.query(), e.getMessage());
            }
        }
        return result;
    }

    private List<ImageResource> collectIllustrations(ImageCollectionPlan plan) {
        List<ImageResource> result = new ArrayList<>();
        if (CollUtil.isEmpty(plan.getIllustrationTasks())) {
            return result;
        }
        for (ImageCollectionPlan.IllustrationTask task : plan.getIllustrationTasks()) {
            try {
                List<ImageResource> images = undrawIllustrationTool.searchIllustrations(task.query());
                if (images != null) {
                    result.addAll(images);
                }
            } catch (Exception e) {
                log.error("插画搜索失败 [{}]: {}", task.query(), e.getMessage());
            }
        }
        return result;
    }

    private List<ImageResource> collectDiagrams(ImageCollectionPlan plan) {
        List<ImageResource> result = new ArrayList<>();
        if (CollUtil.isEmpty(plan.getDiagramTasks())) {
            return result;
        }
        for (ImageCollectionPlan.DiagramTask task : plan.getDiagramTasks()) {
            try {
                List<ImageResource> images = mermaidDiagramTool.generateMermaidDiagram(
                        task.mermaidCode(), task.description());
                if (images != null) {
                    result.addAll(images);
                }
            } catch (Exception e) {
                log.error("架构图生成失败 [{}]: {}", task.description(), e.getMessage());
            }
        }
        return result;
    }

    private String buildEnhancedPrompt(String originalPrompt, String designRef, List<ImageResource> allImages) {
        StringBuilder sb = new StringBuilder();
        sb.append(originalPrompt);
        if (designRef != null && !designRef.isEmpty()) {
            sb.append(designRef);
        }
        if (CollUtil.isNotEmpty(allImages)) {
            sb.append("\n\n## 可用素材资源\n");
            sb.append("请在生成网站使用以下图片资源，将这些图片合理地嵌入到网站的相应位置中。\n");
            int contentCount = 0, illuCount = 0, archCount = 0;
            int totalCount = 0;
            for (ImageResource image : allImages) {
                if (totalCount >= maxTotalImages) {
                    break;
                }
                boolean skip = switch (image.getCategory()) {
                    case CONTENT -> contentCount++ >= maxImagesPerCategory;
                    case ILLUSTRATION -> illuCount++ >= maxImagesPerCategory;
                    case ARCHITECTURE -> archCount++ >= maxImagesPerCategory;
                };
                if (skip) {
                    continue;
                }
                totalCount++;
                sb.append("- ")
                        .append(image.getCategory().getText())
                        .append("：")
                        .append(image.getDescription())
                        .append("（")
                        .append(image.getUrl())
                        .append("）\n");
            }
            log.info("提示词增强完成，原始长度: {}, 增强后长度: {}, 注入图片: {}张",
                    originalPrompt.length(), sb.length(), totalCount);
        }
        return sb.toString();
    }

    private int sizeOf(List<?> list) {
        return list == null ? 0 : list.size();
    }

    private void addIfPresent(List<ImageResource> target, CompletableFuture<List<ImageResource>> future) {
        try {
            List<ImageResource> images = future.getNow(null);
            if (images != null) {
                target.addAll(images);
            }
        } catch (Exception e) {
            log.error("获取采集结果失败: {}", e.getMessage());
        }
    }
}
