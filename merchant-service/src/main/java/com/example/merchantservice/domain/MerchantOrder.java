package com.example.merchantservice.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "merchant_orders",
       uniqueConstraints = @UniqueConstraint(columnNames = "processed_event_id"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID subOrderId;
    private UUID globalOrderId;
    private String merchantId;

    @Enumerated(EnumType.STRING)
    private MerchantOrderStatus status;

    @Column(unique = true)
    private String processedEventId;

    private LocalDateTime createdAt;
}
