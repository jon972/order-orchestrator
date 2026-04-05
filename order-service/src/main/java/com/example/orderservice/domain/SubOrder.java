package com.example.orderservice.domain;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "sub_orders")
public class SubOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "global_order_id")
    private GlobalOrder globalOrder;

    private String merchantId;

    @Enumerated(EnumType.STRING)
    private SubOrderStatus status;

    public SubOrder() {}

    public SubOrder(UUID id, GlobalOrder globalOrder, String merchantId, SubOrderStatus status) {
        this.id = id;
        this.globalOrder = globalOrder;
        this.merchantId = merchantId;
        this.status = status;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public GlobalOrder getGlobalOrder() { return globalOrder; }
    public void setGlobalOrder(GlobalOrder globalOrder) { this.globalOrder = globalOrder; }

    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public SubOrderStatus getStatus() { return status; }
    public void setStatus(SubOrderStatus status) { this.status = status; }

    public static class Builder {
        private UUID id;
        private GlobalOrder globalOrder;
        private String merchantId;
        private SubOrderStatus status;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder globalOrder(GlobalOrder globalOrder) { this.globalOrder = globalOrder; return this; }
        public Builder merchantId(String merchantId) { this.merchantId = merchantId; return this; }
        public Builder status(SubOrderStatus status) { this.status = status; return this; }

        public SubOrder build() {
            return new SubOrder(id, globalOrder, merchantId, status);
        }
    }
}
