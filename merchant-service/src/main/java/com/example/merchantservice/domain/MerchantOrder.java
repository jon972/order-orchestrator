package com.example.merchantservice.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "merchant_orders",
       uniqueConstraints = @UniqueConstraint(columnNames = "processed_event_id"))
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

    public MerchantOrder() {}

    public MerchantOrder(UUID id, UUID subOrderId, UUID globalOrderId, String merchantId, MerchantOrderStatus status, String processedEventId, LocalDateTime createdAt) {
        this.id = id;
        this.subOrderId = subOrderId;
        this.globalOrderId = globalOrderId;
        this.merchantId = merchantId;
        this.status = status;
        this.processedEventId = processedEventId;
        this.createdAt = createdAt;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getSubOrderId() { return subOrderId; }
    public void setSubOrderId(UUID subOrderId) { this.subOrderId = subOrderId; }

    public UUID getGlobalOrderId() { return globalOrderId; }
    public void setGlobalOrderId(UUID globalOrderId) { this.globalOrderId = globalOrderId; }

    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public MerchantOrderStatus getStatus() { return status; }
    public void setStatus(MerchantOrderStatus status) { this.status = status; }

    public String getProcessedEventId() { return processedEventId; }
    public void setProcessedEventId(String processedEventId) { this.processedEventId = processedEventId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static class Builder {
        private UUID id;
        private UUID subOrderId;
        private UUID globalOrderId;
        private String merchantId;
        private MerchantOrderStatus status;
        private String processedEventId;
        private LocalDateTime createdAt;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder subOrderId(UUID subOrderId) { this.subOrderId = subOrderId; return this; }
        public Builder globalOrderId(UUID globalOrderId) { this.globalOrderId = globalOrderId; return this; }
        public Builder merchantId(String merchantId) { this.merchantId = merchantId; return this; }
        public Builder status(MerchantOrderStatus status) { this.status = status; return this; }
        public Builder processedEventId(String processedEventId) { this.processedEventId = processedEventId; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public MerchantOrder build() {
            return new MerchantOrder(id, subOrderId, globalOrderId, merchantId, status, processedEventId, createdAt);
        }
    }
}
