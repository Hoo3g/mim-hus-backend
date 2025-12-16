package com.mimhus.notification_module.sender.config;

import com.mimhus.notification_module.config.BaseKafkaConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.listener.ContainerProperties;

import java.util.Map;

@Configuration
public class SenderKafkaConfig extends BaseKafkaConfig {

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    @Value("${sender.kafka.group-id:notification-sender-group}")
    private String groupId;

    @Bean
    public ConsumerFactory<String, String> senderConsumerFactory() {
        Map<String, Object> config = baseConsumerConfig(bootstrapServers, groupId);
        // Sender dùng manual commit để đảm bảo message được xử lý xong
        config.put("enable.auto.commit", false);
        config.put("max.poll.records", 10); // Giới hạn số message mỗi lần poll
        return new DefaultKafkaConsumerFactory<>(config);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> senderKafkaListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(senderConsumerFactory());
        factory.setConcurrency(2); // Sender cần ít thread hơn
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL);
        // Retry khi xử lý lỗi
        factory.setCommonErrorHandler(
                new org.springframework.kafka.listener.DefaultErrorHandler(
                        new org.springframework.util.backoff.FixedBackOff(1000L, 3L)
                )
        );
        return factory;
    }

    @Bean
    public ProducerFactory<String, String> senderProducerFactory() {
        Map<String, Object> config = baseProducerConfig(bootstrapServers);
        config.put("acks", "1"); // Sender không cần acks=all
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, String> senderKafkaTemplate() {
        return new KafkaTemplate<>(senderProducerFactory());
    }
}