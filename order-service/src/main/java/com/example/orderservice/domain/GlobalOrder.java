package com.example.orderservice.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "global_orders")
public class GlobalOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private GlobalOrderStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "globalOrder", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<SubOrder> subOrders = new ArrayList<>();

    public GlobalOrder() {}

    public GlobalOrder(UUID id, GlobalOrderStatus status, LocalDateTime createdAt, LocalDateTime updatedAt, List<SubOrder> subOrders) {
        this.id = id;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.subOrders = subOrders != null ? subOrders : new ArrayList<>();
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public GlobalOrderStatus getStatus() { return status; }
    public void setStatus(GlobalOrderStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<SubOrder> getSubOrders() { return subOrders; }
    public void setSubOrders(List<SubOrder> subOrders) { this.subOrders = subOrders; }

    public static class Builder {
        private UUID id;
        private GlobalOrderStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<SubOrder> subOrders = new ArrayList<>();

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder status(GlobalOrderStatus status) { this.status = status; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public Builder subOrders(List<SubOrder> subOrders) { this.subOrders = subOrders; return this; }

        public GlobalOrder build() {
            return new GlobalOrder(id, status, createdAt, updatedAt, subOrders);
        }
    }
}
