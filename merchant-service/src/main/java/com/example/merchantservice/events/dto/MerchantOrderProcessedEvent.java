package com.example.merchantservice.events.dto;

import java.time.Instant;
import java.util.UUID;

public class MerchantOrderProcessedEvent {

    private String eventId;
    private UUID subOrderId;
    private UUID globalOrderId;
    private String merchantId;
    private String status;
    private String reason;
    private Instant timestamp;

    public MerchantOrderProcessedEvent() {}

    public MerchantOrderProcessedEvent(String eventId, UUID subOrderId, UUID globalOrderId, String merchantId, String status, String reason, Instant timestamp) {
        this.eventId = eventId;
        this.subOrderId = subOrderId;
        this.globalOrderId = globalOrderId;
        this.merchantId = merchantId;
        this.status = status;
        this.reason = reason;
        this.timestamp = timestamp;
    }

    public static Builder builder() { return new Builder(); }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public UUID getSubOrderId() { return subOrderId; }
    public void setSubOrderId(UUID subOrderId) { this.subOrderId = subOrderId; }

    public UUID getGlobalOrderId() { return globalOrderId; }
    public void setGlobalOrderId(UUID globalOrderId) { this.globalOrderId = globalOrderId; }

    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public static class Builder {
        private String eventId;
        private UUID subOrderId;
        private UUID globalOrderId;
        private String merchantId;
        private String status;
        private String reason;
        private Instant timestamp;

        public Builder eventId(String eventId) { this.eventId = eventId; return this; }
        public Builder subOrderId(UUID subOrderId) { this.subOrderId = subOrderId; return this; }
        public Builder globalOrderId(UUID globalOrderId) { this.globalOrderId = globalOrderId; return this; }
        public Builder merchantId(String merchantId) { this.merchantId = merchantId; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder reason(String reason) { this.reason = reason; return this; }
        public Builder timestamp(Instant timestamp) { this.timestamp = timestamp; return this; }

        public MerchantOrderProcessedEvent build() {
            return new MerchantOrderProcessedEvent(eventId, subOrderId, globalOrderId, merchantId, status, reason, timestamp);
        }
    }
}
