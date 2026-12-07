package org.subbu.workflow;

import java.util.List;
import java.util.Map;

public record ContentResult(
        String topic,
        List<String> research,
        String script,
        String voiceover,
        List<String> scenes,
        List<String> video_assets,
        List<String> audio_assets,
        List<String> subtitles,
        List<String> thumbnails,
        List<String> titles,
        List<String> descriptions,
        List<String> tags,
        List<String> hashtags,
        Map<String, String> compliance_report,
        Map<String, String> analytics_report,
        String youtube_url,
        String instagram_url,
        Map<String, String> agent_reports,
        String provider_used,
        List<String> provider_switches,
        String cost_estimate,
        String status) {

    public static ContentResult from(WorkflowCheckpoint checkpoint) {
        Map<String, String> outputs = checkpoint.outputs();
        return new ContentResult(
                checkpoint.topic(),
                values(outputs, WorkflowStage.RESEARCH, WorkflowStage.FACT_CHECK),
                output(outputs, WorkflowStage.SCRIPT_GENERATION),
                output(outputs, WorkflowStage.VOICE_GENERATION),
                values(outputs, WorkflowStage.SCENE_PLANNING),
                values(outputs, WorkflowStage.VIDEO_GENERATION),
                values(outputs, WorkflowStage.VOICE_GENERATION, WorkflowStage.MUSIC),
                values(outputs, WorkflowStage.SUBTITLES),
                values(outputs, WorkflowStage.THUMBNAILS),
                values(outputs, WorkflowStage.SEO),
                values(outputs, WorkflowStage.SEO, WorkflowStage.METADATA),
                values(outputs, WorkflowStage.SEO, WorkflowStage.METADATA),
                values(outputs, WorkflowStage.SEO, WorkflowStage.METADATA),
                reports(outputs, WorkflowStage.COMPLIANCE, WorkflowStage.FINAL_VALIDATION),
                reports(outputs, WorkflowStage.ANALYTICS, WorkflowStage.LEARNING),
                "",
                "",
                outputs,
                checkpoint.providerUsed(),
                checkpoint.providerSwitches(),
                "unknown (provider cost reporting is not configured)",
                checkpoint.status());
    }

    private static String output(Map<String, String> outputs, WorkflowStage stage) {
        return outputs.getOrDefault(stage.name(), "");
    }

    private static List<String> values(Map<String, String> outputs, WorkflowStage... stages) {
        return java.util.Arrays.stream(stages)
                .map(stage -> output(outputs, stage))
                .filter(value -> !value.isBlank())
                .toList();
    }

    private static Map<String, String> reports(Map<String, String> outputs, WorkflowStage... stages) {
        return java.util.Arrays.stream(stages)
                .filter(stage -> outputs.containsKey(stage.name()))
                .collect(java.util.stream.Collectors.toUnmodifiableMap(
                        Enum::name, stage -> outputs.get(stage.name())));
    }
}
