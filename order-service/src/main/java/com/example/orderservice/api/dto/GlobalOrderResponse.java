package com.example.orderservice.api.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class GlobalOrderResponse {

    private UUID id;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SubOrderResponse> subOrders;

    public GlobalOrderResponse() {}

    public GlobalOrderResponse(UUID id, String status, LocalDateTime createdAt, LocalDateTime updatedAt, List<SubOrderResponse> subOrders) {
        this.id = id;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.subOrders = subOrders;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<SubOrderResponse> getSubOrders() { return subOrders; }
    public void setSubOrders(List<SubOrderResponse> subOrders) { this.subOrders = subOrders; }

    public static class Builder {
        private UUID id;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<SubOrderResponse> subOrders;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public Builder subOrders(List<SubOrderResponse> subOrders) { this.subOrders = subOrders; return this; }

        public GlobalOrderResponse build() {
            return new GlobalOrderResponse(id, status, createdAt, updatedAt, subOrders);
        }
    }
}
