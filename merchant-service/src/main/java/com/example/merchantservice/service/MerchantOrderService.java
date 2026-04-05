package com.example.merchantservice.service;

import com.example.merchantservice.domain.MerchantOrder;
import com.example.merchantservice.domain.MerchantOrderRepository;
import com.example.merchantservice.domain.MerchantOrderStatus;
import com.example.merchantservice.events.MerchantOrderProcessedProducer;
import com.example.merchantservice.events.dto.MerchantOrderCreatedEvent;
import com.example.merchantservice.events.dto.MerchantOrderProcessedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
public class MerchantOrderService {

    private static final Logger log = LoggerFactory.getLogger(MerchantOrderService.class);

    private final MerchantOrderRepository merchantOrderRepository;
    private final MerchantOrderProcessedProducer producer;

    @Value("${merchant.id}")
    private String merchantId;

    @Value("${merchant.failure-probability:0.3}")
    private double failureProbability;

    private final Random random = new Random();

    public MerchantOrderService(MerchantOrderRepository merchantOrderRepository, MerchantOrderProcessedProducer producer) {
        this.merchantOrderRepository = merchantOrderRepository;
        this.producer = producer;
    }

    @Transactional
    public void process(MerchantOrderCreatedEvent event) {
        boolean success = random.nextDouble() > failureProbability;
        MerchantOrderStatus status = success ? MerchantOrderStatus.SUCCESS : MerchantOrderStatus.FAILED;

        MerchantOrder order = MerchantOrder.builder()
                .subOrderId(event.getSubOrderId())
                .globalOrderId(event.getGlobalOrderId())
                .merchantId(event.getMerchantId())
                .status(status)
                .processedEventId(event.getEventId())
                .createdAt(LocalDateTime.now())
                .build();

        merchantOrderRepository.save(order);
        log.info("[{}] Processed subOrderId={}, result={}", merchantId, event.getSubOrderId(), status);

        MerchantOrderProcessedEvent response = MerchantOrderProcessedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .subOrderId(event.getSubOrderId())
                .globalOrderId(event.getGlobalOrderId())
                .merchantId(event.getMerchantId())
                .status(status.name())
                .reason(success ? null : "Simulated processing failure")
                .timestamp(Instant.now())
                .build();

        producer.publish(response);
    }
}
