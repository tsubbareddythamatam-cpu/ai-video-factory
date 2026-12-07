package org.subbu.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Collectors;

public final class ContentWorkflow {
    private final ProviderManager providers;
    private final ObjectMapper mapper;

    public ContentWorkflow(ProviderManager providers, ObjectMapper mapper) {
        this.providers = providers;
        this.mapper = mapper;
    }

    public WorkflowCheckpoint run(WorkflowCheckpoint checkpoint, Path checkpointPath)
            throws ProviderException, IOException {
        validate(checkpoint);
        WorkflowCheckpoint current = checkpoint;
        save(current, checkpointPath);
        for (WorkflowStage stage : WorkflowStage.values()) {
            if (current.outputs().containsKey(stage.name())) {
                continue;
            }
            String previousOutputs = current.outputs().entrySet().stream()
                    .map(entry -> entry.getKey() + ":\n" + entry.getValue())
                    .collect(Collectors.joining("\n\n"));
            ProviderManager.Generation generated = providers.generate(stage, current.topic(), previousOutputs);
            String output = generated.output();
            if (stage == WorkflowStage.YOUTUBE_PUBLISHING || stage == WorkflowStage.INSTAGRAM_PUBLISHING) {
                output += "\nPUBLISHING_STATUS=disabled; no upload or publication was performed.";
            }
            current = current.withOutput(
                    stage, output, generated.providerName(), generated.switchEvents());
            save(current, checkpointPath);
        }
        current = current.completed();
        save(current, checkpointPath);
        return current;
    }

    private void validate(WorkflowCheckpoint checkpoint) {
        if (checkpoint.version() != 1) {
            throw new IllegalArgumentException("Unsupported checkpoint version: " + checkpoint.version());
        }
        if (checkpoint.topic() == null || checkpoint.topic().isBlank()) {
            throw new IllegalArgumentException("Checkpoint topic must not be blank");
        }
        if (!"in_progress".equals(checkpoint.status()) && !"completed".equals(checkpoint.status())) {
            throw new IllegalArgumentException("Unsupported checkpoint status: " + checkpoint.status());
        }
        for (var entry : checkpoint.outputs().entrySet()) {
            try {
                WorkflowStage.valueOf(entry.getKey());
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Unknown workflow stage in checkpoint: " + entry.getKey(), exception);
            }
            if (entry.getValue() == null || entry.getValue().isBlank()) {
                throw new IllegalArgumentException("Checkpoint output must not be blank for stage: " + entry.getKey());
            }
        }
    }

    private void save(WorkflowCheckpoint checkpoint, Path destination) throws IOException {
        Path absolutePath = destination.toAbsolutePath();
        Path parent = absolutePath.getParent();
        Files.createDirectories(parent);
        String prefix = absolutePath.getFileName().toString();
        if (prefix.length() < 3) {
            prefix = (prefix + "___").substring(0, 3);
        }
        Path temporaryFile = Files.createTempFile(parent, prefix, ".tmp");
        try {
            mapper.writeValue(temporaryFile.toFile(), checkpoint);
            try {
                Files.move(temporaryFile, absolutePath, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, absolutePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
