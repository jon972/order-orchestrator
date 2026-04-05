package com.example.orderservice.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GlobalOrderResponse {

    private UUID id;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SubOrderResponse> subOrders;
}
