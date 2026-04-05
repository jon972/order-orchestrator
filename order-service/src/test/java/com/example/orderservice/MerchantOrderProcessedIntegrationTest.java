package com.example.orderservice;

import com.example.orderservice.domain.*;
import com.example.orderservice.events.dto.MerchantOrderProcessedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@EmbeddedKafka(
        partitions = 1,
        topics = {"merchant-order-processed"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
@TestPropertySource(properties = "spring.kafka.consumer.auto-offset-reset=earliest")
@DirtiesContext
class MerchantOrderProcessedIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private GlobalOrderRepository globalOrderRepository;

    @Autowired
    private SubOrderRepository subOrderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        subOrderRepository.deleteAll();
        globalOrderRepository.deleteAll();
    }

    @Test
    void should_transition_to_COMPLETED_when_all_suborders_succeed() throws Exception {
        GlobalOrder globalOrder = globalOrderRepository.save(GlobalOrder.builder()
                .status(GlobalOrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        SubOrder sub1 = subOrderRepository.save(SubOrder.builder()
                .globalOrder(globalOrder).merchantId("merchant-1").status(SubOrderStatus.PENDING).build());
        SubOrder sub2 = subOrderRepository.save(SubOrder.builder()
                .globalOrder(globalOrder).merchantId("merchant-2").status(SubOrderStatus.PENDING).build());

        final UUID globalOrderId = globalOrder.getId();
        final UUID sub1Id = sub1.getId();
        final UUID sub2Id = sub2.getId();

        // Process sub1 as SUCCESS
        publishProcessedEvent(sub1Id, globalOrderId, "merchant-1", "SUCCESS");

        // Wait for sub1 to be updated, then verify GlobalOrder still PENDING
        await().atMost(10, SECONDS).untilAsserted(() ->
                assertThat(subOrderRepository.findById(sub1Id).orElseThrow().getStatus())
                        .isEqualTo(SubOrderStatus.SUCCESS)
        );
        assertThat(globalOrderRepository.findById(globalOrderId).orElseThrow().getStatus())
                .isEqualTo(GlobalOrderStatus.PENDING);

        // Process sub2 as SUCCESS
        publishProcessedEvent(sub2Id, globalOrderId, "merchant-2", "SUCCESS");

        // GlobalOrder should now be COMPLETED
        await().atMost(10, SECONDS).untilAsserted(() ->
                assertThat(globalOrderRepository.findById(globalOrderId).orElseThrow().getStatus())
                        .isEqualTo(GlobalOrderStatus.COMPLETED)
        );
    }

    @Test
    void should_transition_to_PARTIALLY_COMPLETED_on_mixed_results() throws Exception {
        GlobalOrder globalOrder = globalOrderRepository.save(GlobalOrder.builder()
                .status(GlobalOrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        SubOrder sub1 = subOrderRepository.save(SubOrder.builder()
                .globalOrder(globalOrder).merchantId("merchant-1").status(SubOrderStatus.PENDING).build());
        SubOrder sub2 = subOrderRepository.save(SubOrder.builder()
                .globalOrder(globalOrder).merchantId("merchant-2").status(SubOrderStatus.PENDING).build());

        final UUID globalOrderId = globalOrder.getId();

        publishProcessedEvent(sub1.getId(), globalOrderId, "merchant-1", "SUCCESS");
        publishProcessedEvent(sub2.getId(), globalOrderId, "merchant-2", "FAILED");

        await().atMost(10, SECONDS).untilAsserted(() ->
                assertThat(globalOrderRepository.findById(globalOrderId).orElseThrow().getStatus())
                        .isEqualTo(GlobalOrderStatus.PARTIALLY_COMPLETED)
        );
    }

    @Test
    void should_transition_to_FAILED_when_all_suborders_fail() throws Exception {
        GlobalOrder globalOrder = globalOrderRepository.save(GlobalOrder.builder()
                .status(GlobalOrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        SubOrder sub1 = subOrderRepository.save(SubOrder.builder()
                .globalOrder(globalOrder).merchantId("merchant-1").status(SubOrderStatus.PENDING).build());
        SubOrder sub2 = subOrderRepository.save(SubOrder.builder()
                .globalOrder(globalOrder).merchantId("merchant-2").status(SubOrderStatus.PENDING).build());

        final UUID globalOrderId = globalOrder.getId();

        publishProcessedEvent(sub1.getId(), globalOrderId, "merchant-1", "FAILED");
        publishProcessedEvent(sub2.getId(), globalOrderId, "merchant-2", "FAILED");

        await().atMost(10, SECONDS).untilAsserted(() ->
                assertThat(globalOrderRepository.findById(globalOrderId).orElseThrow().getStatus())
                        .isEqualTo(GlobalOrderStatus.FAILED)
        );
    }

    private void publishProcessedEvent(UUID subOrderId, UUID globalOrderId, String merchantId, String status) throws Exception {
        MerchantOrderProcessedEvent event = MerchantOrderProcessedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .subOrderId(subOrderId)
                .globalOrderId(globalOrderId)
                .merchantId(merchantId)
                .status(status)
                .timestamp(Instant.now())
                .build();
        kafkaTemplate.send("merchant-order-processed", merchantId, objectMapper.writeValueAsString(event));
    }
}
