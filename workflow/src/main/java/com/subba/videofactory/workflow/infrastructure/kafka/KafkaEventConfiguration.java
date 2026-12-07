package com.subba.videofactory.workflow.infrastructure.kafka;

import com.subba.videofactory.common.events.EventTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class KafkaEventConfiguration {
    @Bean
    List<NewTopic> videoFactoryTopics() {
        List<NewTopic> topics = new ArrayList<>();
        for (String name : EventTopics.all()) {
            topics.add(TopicBuilder.name(name).partitions(3).replicas(1).build());
            topics.add(TopicBuilder.name(name + ".DLQ").partitions(3).replicas(1).build());
        }
        return List.copyOf(topics);
    }
}
