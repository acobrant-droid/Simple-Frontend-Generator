package com.ccyv1.ccy_ai.ai.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ImageCollectionPlan implements Serializable {

    private List<ImageSearchTask> contentImageTasks;

    private List<IllustrationTask> illustrationTasks;

    private List<DiagramTask> diagramTasks;

    public record ImageSearchTask(String query) implements Serializable {}

    public record IllustrationTask(String query) implements Serializable {}

    public record DiagramTask(String mermaidCode, String description) implements Serializable {}
}
