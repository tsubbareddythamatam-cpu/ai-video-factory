package org.subbu.workflow;

import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ProviderManager {
    private static final List<String> PROVIDER_ORDER = List.of(
            "GEMINI", "GPT", "CLAUDE", "GROK", "DEEPSEEK", "QWEN", "MISTRAL",
            "LLAMA", "PHI", "OLLAMA", "LOCAL MODELS");
    private final List<ContentProvider> providers;

    public ProviderManager(List<ContentProvider> providers) {
        this.providers = providers.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt((ContentProvider provider) -> providerOrder(provider.name()))
                        .thenComparingInt(ContentProvider::priority))
                .toList();
    }

    private static int providerOrder(String name) {
        String normalized = name.trim().toUpperCase(java.util.Locale.ROOT);
        if (normalized.equals("DEMO")) {
            return Integer.MAX_VALUE;
        }
        int configuredOrder = PROVIDER_ORDER.indexOf(normalized);
        return configuredOrder >= 0 ? configuredOrder : PROVIDER_ORDER.size();
    }

    public Generation generate(WorkflowStage stage, String topic, String previousOutputs)
            throws ProviderException {
        if (providers.isEmpty()) {
            throw new ProviderException("No content providers are configured. Add a ServiceLoader provider or use --demo.");
        }

        ProviderException failures = new ProviderException("All configured providers failed for stage " + stage);
        String previousProvider = null;
        List<String> switchEvents = new ArrayList<>();
        for (ContentProvider provider : providers) {
            if (previousProvider != null) {
                switchEvents.add(previousProvider + " -> " + provider.name() + " for " + stage);
            }
            try {
                String output = provider.generate(stage, topic, previousOutputs);
                if (output == null || output.isBlank()) {
                    throw new ProviderException("Provider " + provider.name() + " returned empty output");
                }
                return new Generation(output, provider.name(), switchEvents);
            } catch (ProviderException exception) {
                failures.addSuppressed(new ProviderException(provider.name() + ": " + exception.getMessage(), exception));
                previousProvider = provider.name();
            }
        }
        throw failures;
    }

    public record Generation(String output, String providerName, List<String> switchEvents) {
        public Generation {
            switchEvents = List.copyOf(switchEvents);
        }
    }
}
