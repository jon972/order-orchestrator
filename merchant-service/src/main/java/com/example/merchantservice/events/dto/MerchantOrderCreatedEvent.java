package com.example.merchantservice.events.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class MerchantOrderCreatedEvent {

    private String eventId;
    private UUID subOrderId;
    private UUID globalOrderId;
    private String merchantId;
    private List<OrderItemDto> items;
    private Instant timestamp;

    public MerchantOrderCreatedEvent() {}

    public MerchantOrderCreatedEvent(String eventId, UUID subOrderId, UUID globalOrderId, String merchantId, List<OrderItemDto> items, Instant timestamp) {
        this.eventId = eventId;
        this.subOrderId = subOrderId;
        this.globalOrderId = globalOrderId;
        this.merchantId = merchantId;
        this.items = items;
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

    public List<OrderItemDto> getItems() { return items; }
    public void setItems(List<OrderItemDto> items) { this.items = items; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public static class Builder {
        private String eventId;
        private UUID subOrderId;
        private UUID globalOrderId;
        private String merchantId;
        private List<OrderItemDto> items;
        private Instant timestamp;

        public Builder eventId(String eventId) { this.eventId = eventId; return this; }
        public Builder subOrderId(UUID subOrderId) { this.subOrderId = subOrderId; return this; }
        public Builder globalOrderId(UUID globalOrderId) { this.globalOrderId = globalOrderId; return this; }
        public Builder merchantId(String merchantId) { this.merchantId = merchantId; return this; }
        public Builder items(List<OrderItemDto> items) { this.items = items; return this; }
        public Builder timestamp(Instant timestamp) { this.timestamp = timestamp; return this; }

        public MerchantOrderCreatedEvent build() {
            return new MerchantOrderCreatedEvent(eventId, subOrderId, globalOrderId, merchantId, items, timestamp);
        }
    }
}
