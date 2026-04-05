package com.example.merchantservice.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MerchantOrderRepository extends JpaRepository<MerchantOrder, UUID> {
    boolean existsByProcessedEventId(String processedEventId);
}
