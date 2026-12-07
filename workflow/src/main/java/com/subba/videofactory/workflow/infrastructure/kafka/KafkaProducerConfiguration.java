package com.subba.videofactory.workflow.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.subba.videofactory.common.events.PlatformEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

@Configuration
public class KafkaProducerConfiguration {
    @Bean
    ProducerFactory<String, PlatformEvent> platformEventProducerFactory(
            KafkaProperties properties, ObjectMapper objectMapper) {
        var config = properties.buildProducerProperties();
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        var factory = new DefaultKafkaProducerFactory<String, PlatformEvent>(config);
        factory.setValueSerializer(new JsonSerializer<>(objectMapper));
        return factory;
    }

    @Bean
    KafkaTemplate<String, PlatformEvent> platformEventKafkaTemplate(
            ProducerFactory<String, PlatformEvent> platformEventProducerFactory) {
        return new KafkaTemplate<>(platformEventProducerFactory);
    }
}
