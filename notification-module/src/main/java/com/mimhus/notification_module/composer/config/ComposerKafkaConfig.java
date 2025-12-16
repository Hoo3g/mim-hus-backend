package com.mimhus.notification_module.composer.config;

import com.mimhus.notification_module.config.BaseKafkaConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.listener.ContainerProperties;

import java.util.Map;

@Configuration
public class ComposerKafkaConfig extends BaseKafkaConfig {

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    @Value("${composer.kafka.group-id:notification-composer-group}")
    private String groupId;

    @Bean
    public ConsumerFactory<String, String> composerConsumerFactory() {
        Map<String, Object> config = baseConsumerConfig(bootstrapServers, groupId);
        // Composer dùng auto-commit để đơn giản hóa
        config.put("enable.auto.commit", true);
        config.put("auto.commit.interval.ms", 1000);
        return new DefaultKafkaConsumerFactory<>(config);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> composerKafkaListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(composerConsumerFactory());
        factory.setConcurrency(3); // Số thread xử lý đồng thời
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.BATCH);
        return factory;
    }

    @Bean
    public ProducerFactory<String, String> composerProducerFactory() {
        Map<String, Object> config = baseProducerConfig(bootstrapServers);
        // Đảm bảo message được gửi thành công
        config.put("acks", "all");
        config.put("retries", 3);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, String> composerKafkaTemplate() {
        return new KafkaTemplate<>(composerProducerFactory());
    }
}