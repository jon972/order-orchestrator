package com.example.merchantservice.events;

import com.example.merchantservice.domain.MerchantOrderRepository;
import com.example.merchantservice.events.dto.MerchantOrderCreatedEvent;
import com.example.merchantservice.service.MerchantOrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class MerchantOrderCreatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(MerchantOrderCreatedConsumer.class);

    private final MerchantOrderService merchantOrderService;
    private final MerchantOrderRepository merchantOrderRepository;
    private final ObjectMapper objectMapper;

    @Value("${merchant.id}")
    private String merchantId;

    public MerchantOrderCreatedConsumer(MerchantOrderService merchantOrderService, MerchantOrderRepository merchantOrderRepository, ObjectMapper objectMapper) {
        this.merchantOrderService = merchantOrderService;
        this.merchantOrderRepository = merchantOrderRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "merchant-order-created", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String message, Acknowledgment ack) {
        try {
            MerchantOrderCreatedEvent event = objectMapper.readValue(message, MerchantOrderCreatedEvent.class);

            if (!merchantId.equals(event.getMerchantId())) {
                ack.acknowledge();
                return;
            }

            log.info("[{}] Received merchant-order-created: subOrderId={}", merchantId, event.getSubOrderId());

            if (merchantOrderRepository.existsByProcessedEventId(event.getEventId())) {
                log.warn("[{}] Duplicate event {}, skipping", merchantId, event.getEventId());
                ack.acknowledge();
                return;
            }

            merchantOrderService.process(event);
            ack.acknowledge();

        } catch (DataIntegrityViolationException e) {
            log.warn("[{}] Duplicate event detected by DB constraint, skipping", merchantId);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("[{}] Error processing merchant-order-created event", merchantId, e);
            ack.acknowledge();
        }
    }
}
