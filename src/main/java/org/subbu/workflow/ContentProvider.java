package org.subbu.workflow;

public interface ContentProvider {
    String name();

    int priority();

    String generate(WorkflowStage stage, String topic, String previousOutputs) throws ProviderException;
}
