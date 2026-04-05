package com.example.merchantservice.events.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantOrderProcessedEvent {
    private String eventId;
    private UUID subOrderId;
    private UUID globalOrderId;
    private String merchantId;
    private String status; // "SUCCESS" or "FAILED"
    private String reason;
    private Instant timestamp;
}
