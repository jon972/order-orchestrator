package com.example.orderservice.events;

import com.example.orderservice.events.dto.MerchantOrderCreatedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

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
