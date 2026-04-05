package com.example.orderservice.events;

import com.example.orderservice.events.dto.MerchantOrderCreatedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrderEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishMerchantOrderCreated(MerchantOrderCreatedEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("merchant-order-created", event.getMerchantId(), payload);
            log.info("Published merchant-order-created for subOrderId={}", event.getSubOrderId());
        } catch (Exception e) {
            log.error("Failed to publish merchant-order-created", e);
            throw new RuntimeException(e);
        }
    }
}
