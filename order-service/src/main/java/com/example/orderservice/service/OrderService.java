package com.example.orderservice.service;

import com.example.orderservice.api.dto.CreateOrderRequest;
import com.example.orderservice.api.dto.GlobalOrderResponse;
import com.example.orderservice.api.dto.OrderItemRequest;
import com.example.orderservice.api.dto.SubOrderResponse;
import com.example.orderservice.domain.*;
import com.example.orderservice.events.OrderEventProducer;
import com.example.orderservice.events.dto.MerchantOrderCreatedEvent;
import com.example.orderservice.events.dto.MerchantOrderProcessedEvent;
import com.example.orderservice.events.dto.OrderItemDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final GlobalOrderRepository globalOrderRepository;
    private final SubOrderRepository subOrderRepository;
    private final OrderEventProducer orderEventProducer;

    @Transactional
    public GlobalOrderResponse createOrder(CreateOrderRequest request) {
        GlobalOrder globalOrder = GlobalOrder.builder()
                .status(GlobalOrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        globalOrder = globalOrderRepository.save(globalOrder);

        // Group items by merchantId
        Map<String, List<OrderItemRequest>> byMerchant = request.getItems().stream()
                .collect(Collectors.groupingBy(OrderItemRequest::getMerchantId));

        for (Map.Entry<String, List<OrderItemRequest>> entry : byMerchant.entrySet()) {
            String merchantId = entry.getKey();
            List<OrderItemRequest> items = entry.getValue();

            SubOrder subOrder = SubOrder.builder()
                    .globalOrder(globalOrder)
                    .merchantId(merchantId)
                    .status(SubOrderStatus.PENDING)
                    .build();
            subOrder = subOrderRepository.save(subOrder);

            List<OrderItemDto> itemDtos = items.stream()
                    .map(i -> new OrderItemDto(i.getProductId(), i.getQuantity()))
                    .toList();

            MerchantOrderCreatedEvent event = MerchantOrderCreatedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .subOrderId(subOrder.getId())
                    .globalOrderId(globalOrder.getId())
                    .merchantId(merchantId)
                    .items(itemDtos)
                    .timestamp(Instant.now())
                    .build();

            orderEventProducer.publishMerchantOrderCreated(event);
        }

        return toResponse(globalOrderRepository.findWithSubOrdersById(globalOrder.getId()).orElseThrow());
    }

    @Transactional
    public void handleSubOrderResult(MerchantOrderProcessedEvent event) {
        SubOrder subOrder = subOrderRepository.findById(event.getSubOrderId())
                .orElseThrow(() -> new RuntimeException("SubOrder not found: " + event.getSubOrderId()));

        subOrder.setStatus("SUCCESS".equals(event.getStatus()) ? SubOrderStatus.SUCCESS : SubOrderStatus.FAILED);
        subOrderRepository.save(subOrder);

        List<SubOrder> allSubOrders = subOrderRepository.findAllByGlobalOrderId(event.getGlobalOrderId());
        List<SubOrderStatus> statuses = allSubOrders.stream().map(SubOrder::getStatus).toList();
        GlobalOrderStatus newStatus = GlobalOrderStateCalculator.calculate(statuses);

        GlobalOrder globalOrder = globalOrderRepository.findById(event.getGlobalOrderId())
                .orElseThrow(() -> new RuntimeException("GlobalOrder not found: " + event.getGlobalOrderId()));
        globalOrder.setStatus(newStatus);
        globalOrder.setUpdatedAt(LocalDateTime.now());
        globalOrderRepository.save(globalOrder);

        log.info("Updated globalOrder={} status={}", event.getGlobalOrderId(), newStatus);
    }

    public GlobalOrderResponse getOrder(UUID id) {
        GlobalOrder order = globalOrderRepository.findWithSubOrdersById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
        return toResponse(order);
    }

    private GlobalOrderResponse toResponse(GlobalOrder order) {
        List<SubOrderResponse> subOrderResponses = order.getSubOrders().stream()
                .map(s -> SubOrderResponse.builder()
                        .id(s.getId())
                        .merchantId(s.getMerchantId())
                        .status(s.getStatus().name())
                        .build())
                .toList();
        return GlobalOrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus().name())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .subOrders(subOrderResponses)
                .build();
    }
}
