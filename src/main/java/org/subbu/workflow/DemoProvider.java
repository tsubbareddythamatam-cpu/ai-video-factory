package org.subbu.workflow;

public final class DemoProvider implements ContentProvider {
    @Override
    public String name() {
        return "DEMO";
    }

    @Override
    public int priority() {
        return Integer.MAX_VALUE;
    }

    @Override
    public String generate(WorkflowStage stage, String topic, String previousOutputs) {
        return "[DEMO PLACEHOLDER] " + stage.instruction() + " Topic: " + topic
                + " Verify all claims and sources before publication.";
    }
}
