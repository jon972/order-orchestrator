package com.example.merchantservice;

import com.example.merchantservice.domain.MerchantOrder;
import com.example.merchantservice.domain.MerchantOrderRepository;
import com.example.merchantservice.domain.MerchantOrderStatus;
import com.example.merchantservice.events.dto.MerchantOrderCreatedEvent;
import com.example.merchantservice.events.dto.OrderItemDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@EmbeddedKafka(
        partitions = 1,
        topics = {"merchant-order-created", "merchant-order-processed"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
@ActiveProfiles("merchant1")
@TestPropertySource(properties = "merchant.failure-probability=0")
@DirtiesContext
class MerchantOrderIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private MerchantOrderRepository merchantOrderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        merchantOrderRepository.deleteAll();
    }

    @Test
    void should_save_merchant_order_with_SUCCESS_status() throws Exception {
        UUID subOrderId = UUID.randomUUID();
        UUID globalOrderId = UUID.randomUUID();
        String eventId = UUID.randomUUID().toString();

        MerchantOrderCreatedEvent event = MerchantOrderCreatedEvent.builder()
                .eventId(eventId)
                .subOrderId(subOrderId)
                .globalOrderId(globalOrderId)
                .merchantId("merchant-1")
                .items(List.of(new OrderItemDto("p1", 2)))
                .timestamp(Instant.now())
                .build();

        kafkaTemplate.send("merchant-order-created", "merchant-1", objectMapper.writeValueAsString(event));

        await().atMost(10, SECONDS).untilAsserted(() -> {
            List<MerchantOrder> orders = merchantOrderRepository.findAll();
            assertThat(orders).hasSize(1);
            assertThat(orders.get(0).getSubOrderId()).isEqualTo(subOrderId);
            assertThat(orders.get(0).getStatus()).isEqualTo(MerchantOrderStatus.SUCCESS);
            assertThat(orders.get(0).getProcessedEventId()).isEqualTo(eventId);
        });
    }

    @Test
    void should_ignore_duplicate_event() throws Exception {
        String eventId = UUID.randomUUID().toString();

        MerchantOrderCreatedEvent event = MerchantOrderCreatedEvent.builder()
                .eventId(eventId)
                .subOrderId(UUID.randomUUID())
                .globalOrderId(UUID.randomUUID())
                .merchantId("merchant-1")
                .items(List.of())
                .timestamp(Instant.now())
                .build();

        String payload = objectMapper.writeValueAsString(event);

        kafkaTemplate.send("merchant-order-created", "merchant-1", payload);

        // Wait for first event to be processed
        await().atMost(10, SECONDS).until(() -> merchantOrderRepository.existsByProcessedEventId(eventId));

        // Send duplicate
        kafkaTemplate.send("merchant-order-created", "merchant-1", payload);

        // Give consumer time to process the duplicate, then verify idempotence
        Thread.sleep(2000);
        assertThat(merchantOrderRepository.count()).isEqualTo(1);
    }

    @Test
    void should_ignore_event_for_different_merchant() throws Exception {
        MerchantOrderCreatedEvent event = MerchantOrderCreatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .subOrderId(UUID.randomUUID())
                .globalOrderId(UUID.randomUUID())
                .merchantId("merchant-2")
                .items(List.of())
                .timestamp(Instant.now())
                .build();

        kafkaTemplate.send("merchant-order-created", "merchant-2", objectMapper.writeValueAsString(event));

        // Give consumer time to receive and skip the event
        Thread.sleep(2000);
        assertThat(merchantOrderRepository.findAll()).isEmpty();
    }
}
