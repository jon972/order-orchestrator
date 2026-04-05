package com.example.merchantservice.events;

import com.example.merchantservice.events.dto.MerchantOrderProcessedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MerchantOrderProcessedProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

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
