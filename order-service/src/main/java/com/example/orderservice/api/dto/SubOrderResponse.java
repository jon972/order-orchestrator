package com.example.orderservice.api.dto;

import java.util.UUID;

public class SubOrderResponse {

    private UUID id;
    private String merchantId;
    private String status;

    public SubOrderResponse() {}

    public SubOrderResponse(UUID id, String merchantId, String status) {
        this.id = id;
        this.merchantId = merchantId;
        this.status = status;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public static class Builder {
        private UUID id;
        private String merchantId;
        private String status;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder merchantId(String merchantId) { this.merchantId = merchantId; return this; }
        public Builder status(String status) { this.status = status; return this; }

        public SubOrderResponse build() {
            return new SubOrderResponse(id, merchantId, status);
        }
    }
}
