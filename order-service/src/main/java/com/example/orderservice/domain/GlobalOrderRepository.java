package com.example.orderservice.domain;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GlobalOrderRepository extends JpaRepository<GlobalOrder, UUID> {

    @EntityGraph(attributePaths = "subOrders")
    Optional<GlobalOrder> findWithSubOrdersById(UUID id);
}
