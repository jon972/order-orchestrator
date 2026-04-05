package com.example.merchantservice.events;

import com.example.merchantservice.events.dto.MerchantOrderProcessedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class MerchantOrderProcessedProducer {

    private static final Logger log = LoggerFactory.getLogger(MerchantOrderProcessedProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public MerchantOrderProcessedProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(MerchantOrderProcessedEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("merchant-order-processed", event.getMerchantId(), payload);
            log.info("Published merchant-order-processed: subOrderId={}, status={}",
                    event.getSubOrderId(), event.getStatus());
        } catch (Exception e) {
            log.error("Failed to publish merchant-order-processed", e);
            throw new RuntimeException(e);
        }
    }
}
