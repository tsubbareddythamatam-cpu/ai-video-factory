package org.subbu.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContentWorkflowTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void fallsBackByPriorityAndRecordsEveryProviderSwitch() throws Exception {
        ContentProvider unavailable = provider("GEMINI", 1, true, null);
        ContentProvider throttled = provider("GPT", 2, true, null);
        ContentProvider working = provider("CLAUDE", 3, false, "draft");
        ProviderManager manager = new ProviderManager(List.of(working, unavailable, throttled));

        ProviderManager.Generation generated = manager.generate(WorkflowStage.SCRIPT_GENERATION, "topic", "");

        assertEquals("draft", generated.output());
        assertEquals("CLAUDE", generated.providerName());
        assertEquals(List.of(
                "GEMINI -> GPT for SCRIPT_GENERATION",
                "GPT -> CLAUDE for SCRIPT_GENERATION"), generated.switchEvents());
    }

    @Test
    void followsConfiguredProviderOrderBeforePluginPriority() throws Exception {
        ProviderManager manager = new ProviderManager(List.of(
                provider("GPT", 1, false, "gpt"),
                provider("GEMINI", 100, false, "gemini")));

        assertEquals("GEMINI", manager.generate(
                WorkflowStage.TREND_ANALYSIS, "topic", "").providerName());
    }

    @Test
    void checkpointsEveryStageAndResumeDoesNotRegenerateCompletedStages() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        ContentProvider provider = new ContentProvider() {
            @Override
            public String name() {
                return "TEST";
            }

            @Override
            public int priority() {
                return 1;
            }

            @Override
            public String generate(WorkflowStage stage, String topic, String previousOutputs) {
                calls.incrementAndGet();
                return stage.name();
            }
        };
        ObjectMapper mapper = new ObjectMapper();
        ContentWorkflow workflow = new ContentWorkflow(new ProviderManager(List.of(provider)), mapper);
        Path checkpointPath = temporaryDirectory.resolve("checkpoint.json");

        WorkflowCheckpoint completed = workflow.run(WorkflowCheckpoint.start("test topic"), checkpointPath);
        WorkflowCheckpoint resumed = mapper.readValue(checkpointPath.toFile(), WorkflowCheckpoint.class);
        workflow.run(resumed, checkpointPath);

        assertEquals(WorkflowStage.values().length, calls.get());
        assertEquals("completed", completed.status());
        assertEquals(WorkflowStage.values().length, completed.outputs().size());
        assertTrue(checkpointPath.toFile().isFile());
    }

    @Test
    void reportsFailureWhenNoProviderIsConfigured() {
        ProviderManager manager = new ProviderManager(List.of());

        assertThrows(ProviderException.class,
                () -> manager.generate(WorkflowStage.SCRIPT_GENERATION, "topic", ""));
    }

    @Test
    void includesEveryRequestedWorkflowAgentAndOutputField() throws Exception {
        assertEquals(20, WorkflowStage.values().length);
        WorkflowCheckpoint checkpoint = new ContentWorkflow(
                new ProviderManager(List.of(new DemoProvider())), new ObjectMapper())
                .run(WorkflowCheckpoint.start("all stages"), temporaryDirectory.resolve("all-stages.json"));
        assertEquals("completed", checkpoint.status());
        ContentResult result = ContentResult.from(checkpoint);
        assertEquals("all stages", result.topic());
        assertEquals("", result.youtube_url());
        assertEquals("", result.instagram_url());
        assertEquals(20, result.agent_reports().size());
        assertTrue(result.agent_reports().get("YOUTUBE_PUBLISHING").contains("PUBLISHING_STATUS=disabled"));
        assertTrue(result.agent_reports().get("INSTAGRAM_PUBLISHING").contains("PUBLISHING_STATUS=disabled"));
    }

    private static ContentProvider provider(String name, int priority, boolean fail, String output) {
        return new ContentProvider() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public int priority() {
                return priority;
            }

            @Override
            public String generate(WorkflowStage stage, String topic, String previousOutputs)
                    throws ProviderException {
                if (fail) {
                    throw new ProviderException("temporarily unavailable");
                }
                return output;
            }
        };
    }
}
