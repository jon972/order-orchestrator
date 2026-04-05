package com.example.merchantservice.events;

import com.example.merchantservice.domain.MerchantOrderRepository;
import com.example.merchantservice.events.dto.MerchantOrderCreatedEvent;
import com.example.merchantservice.service.MerchantOrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MerchantOrderCreatedConsumer {

    private final MerchantOrderService merchantOrderService;
    private final MerchantOrderRepository merchantOrderRepository;
    private final ObjectMapper objectMapper;

    @Value("${merchant.id}")
    private String merchantId;

    @KafkaListener(topics = "merchant-order-created", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String message, Acknowledgment ack) {
        try {
            MerchantOrderCreatedEvent event = objectMapper.readValue(message, MerchantOrderCreatedEvent.class);

            // Filter: skip events not for this merchant
            if (!merchantId.equals(event.getMerchantId())) {
                ack.acknowledge();
                return;
            }

            log.info("[{}] Received merchant-order-created: subOrderId={}", merchantId, event.getSubOrderId());

            // Idempotency check
            if (merchantOrderRepository.existsByProcessedEventId(event.getEventId())) {
                log.warn("[{}] Duplicate event {}, skipping", merchantId, event.getEventId());
                ack.acknowledge();
                return;
            }

            merchantOrderService.process(event);
            ack.acknowledge();

        } catch (DataIntegrityViolationException e) {
            // Race condition on idempotency: duplicate insert rejected by DB unique constraint
            log.warn("[{}] Duplicate event detected by DB constraint, skipping", merchantId);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("[{}] Error processing merchant-order-created event", merchantId, e);
            ack.acknowledge();
        }
    }
}
