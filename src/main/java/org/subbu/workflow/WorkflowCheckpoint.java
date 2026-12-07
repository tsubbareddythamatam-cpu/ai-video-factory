package org.subbu.workflow;

import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record WorkflowCheckpoint(
        int version,
        String topic,
        Map<String, String> outputs,
        String providerUsed,
        List<String> providerSwitches,
        String status) {

    public WorkflowCheckpoint {
        outputs = Collections.unmodifiableMap(new LinkedHashMap<>(Objects.requireNonNull(outputs, "outputs")));
        providerSwitches = List.copyOf(Objects.requireNonNull(providerSwitches, "providerSwitches"));
    }

    public static WorkflowCheckpoint start(String topic) {
        return new WorkflowCheckpoint(1, topic, new LinkedHashMap<>(), "", List.of(), "in_progress");
    }

    public WorkflowCheckpoint withOutput(
            WorkflowStage stage, String output, String provider, List<String> switchEvents) {
        Map<String, String> updatedOutputs = new LinkedHashMap<>(outputs);
        updatedOutputs.put(stage.name(), output);
        List<String> updatedSwitches = new java.util.ArrayList<>(providerSwitches);
        updatedSwitches.addAll(switchEvents);
        return new WorkflowCheckpoint(version, topic, updatedOutputs, provider, updatedSwitches, "in_progress");
    }

    public WorkflowCheckpoint completed() {
        return new WorkflowCheckpoint(version, topic, outputs, providerUsed, providerSwitches, "completed");
    }
}
