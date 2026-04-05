package com.example.orderservice.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "global_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GlobalOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private GlobalOrderStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "globalOrder", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<SubOrder> subOrders = new ArrayList<>();
}
