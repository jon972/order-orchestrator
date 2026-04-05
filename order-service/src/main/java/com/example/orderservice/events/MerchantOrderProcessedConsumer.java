package com.example.orderservice.events;

import com.example.orderservice.events.dto.MerchantOrderProcessedEvent;
import com.example.orderservice.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MerchantOrderProcessedConsumer {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "merchant-order-processed", groupId = "order-service-group")
    public void consume(String message, Acknowledgment ack) {
        try {
            MerchantOrderProcessedEvent event = objectMapper.readValue(message, MerchantOrderProcessedEvent.class);
            log.info("Received merchant-order-processed: subOrderId={}, status={}", event.getSubOrderId(), event.getStatus());
            orderService.handleSubOrderResult(event);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Error processing merchant-order-processed event", e);
            ack.acknowledge(); // acknowledge to avoid infinite retry loop
        }
    }
}
