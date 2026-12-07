package org.subbu;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.subbu.workflow.ContentProvider;
import org.subbu.workflow.ContentResult;
import org.subbu.workflow.ContentWorkflow;
import org.subbu.workflow.DemoProvider;
import org.subbu.workflow.ProviderManager;
import org.subbu.workflow.WorkflowCheckpoint;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

public class Main {
    public static void main(String[] args) throws Exception {
        Arguments options = Arguments.parse(args);
        ObjectMapper mapper = new ObjectMapper();
        List<ContentProvider> providers = new ArrayList<>(
                ServiceLoader.load(ContentProvider.class).stream()
                        .map(ServiceLoader.Provider::get)
                        .toList());
        if (options.demo()) {
            providers.add(new DemoProvider());
        }

        ProviderManager providerManager = new ProviderManager(providers);
        ContentWorkflow workflow = new ContentWorkflow(providerManager, mapper);
        WorkflowCheckpoint checkpoint;
        if (options.resume() != null) {
            checkpoint = mapper.readValue(options.resume().toFile(), WorkflowCheckpoint.class);
            if (options.topic() != null && !options.topic().equals(checkpoint.topic())) {
                throw new IllegalArgumentException("--topic must match the topic in the resumed checkpoint");
            }
        } else {
            if (options.topic() == null || options.topic().isBlank()) {
                throw new IllegalArgumentException("--topic is required unless --resume is supplied");
            }
            checkpoint = WorkflowCheckpoint.start(options.topic());
        }

        WorkflowCheckpoint result = workflow.run(checkpoint, options.checkpoint());
        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(ContentResult.from(result)));
    }

    private record Arguments(String topic, Path checkpoint, Path resume, boolean demo) {
        private static Arguments parse(String[] args) {
            String topic = null;
            Path checkpoint = Path.of("content-workflow-checkpoint.json");
            Path resume = null;
            boolean demo = false;
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--topic" -> topic = requireValue(args, ++i, "--topic");
                    case "--checkpoint" -> checkpoint = Path.of(requireValue(args, ++i, "--checkpoint"));
                    case "--resume" -> resume = Path.of(requireValue(args, ++i, "--resume"));
                    case "--demo" -> demo = true;
                    case "--help" -> {
                        System.out.println("Usage: java -jar YoutubeAgents.jar --topic <topic> [--demo] [--checkpoint <file>]");
                        System.out.println("       java -jar YoutubeAgents.jar --resume <file> [--demo]");
                        System.out.println("Publishing is not implemented. Providers are loaded using ServiceLoader.");
                        System.exit(0);
                    }
                    default -> throw new IllegalArgumentException("Unknown option: " + args[i]);
                }
            }
            return new Arguments(topic, checkpoint, resume, demo);
        }

        private static String requireValue(String[] args, int index, String option) {
            if (index >= args.length || args[index].startsWith("--")) {
                throw new IllegalArgumentException("Missing value for " + option);
            }
            return args[index];
        }
    }
}
