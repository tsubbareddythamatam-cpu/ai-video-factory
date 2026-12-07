package com.subba.videofactory.workflow.infrastructure.kafka;

import com.subba.videofactory.common.events.EventTopics;
import com.subba.videofactory.common.events.PlatformEvent;
import com.subba.videofactory.workflow.application.port.EventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class KafkaEventPublisher implements EventPublisher {
    private static final Set<String> ALLOWED_TOPICS = Set.copyOf(EventTopics.all());
    private final KafkaTemplate<String, PlatformEvent> kafka;

    public KafkaEventPublisher(KafkaTemplate<String, PlatformEvent> kafka) {
        this.kafka = kafka;
    }

    @Override
    public void publish(String topic, String key, PlatformEvent event) {
        if (!ALLOWED_TOPICS.contains(topic)) {
            throw new IllegalArgumentException("Unsupported platform event topic: " + topic);
        }
        kafka.send(topic, key, event);
    }
}
