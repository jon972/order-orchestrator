package com.example.orderservice.events;

import com.example.orderservice.events.dto.MerchantOrderProcessedEvent;
import com.example.orderservice.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class MerchantOrderProcessedConsumer {

    private static final Logger log = LoggerFactory.getLogger(MerchantOrderProcessedConsumer.class);

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public MerchantOrderProcessedConsumer(OrderService orderService, ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "merchant-order-processed", groupId = "order-service-group")
    public void consume(String message, Acknowledgment ack) {
        try {
            MerchantOrderProcessedEvent event = objectMapper.readValue(message, MerchantOrderProcessedEvent.class);
            log.info("Received merchant-order-processed: subOrderId={}, status={}", event.getSubOrderId(), event.getStatus());
            orderService.handleSubOrderResult(event);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Error processing merchant-order-processed event", e);
            ack.acknowledge();
        }
    }
}
