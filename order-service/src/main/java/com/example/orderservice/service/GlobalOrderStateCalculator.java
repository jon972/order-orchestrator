package com.example.orderservice.service;

import com.example.orderservice.domain.GlobalOrderStatus;
import com.example.orderservice.domain.SubOrderStatus;

import java.util.List;

public class GlobalOrderStateCalculator {

    public static GlobalOrderStatus calculate(List<SubOrderStatus> statuses) {
        if (statuses.isEmpty()) return GlobalOrderStatus.PENDING;

        boolean anyPending = statuses.stream().anyMatch(s -> s == SubOrderStatus.PENDING);
        if (anyPending) return GlobalOrderStatus.PENDING;

        boolean allSuccess = statuses.stream().allMatch(s -> s == SubOrderStatus.SUCCESS);
        if (allSuccess) return GlobalOrderStatus.COMPLETED;

        boolean allFailed = statuses.stream().allMatch(s -> s == SubOrderStatus.FAILED);
        if (allFailed) return GlobalOrderStatus.FAILED;

        return GlobalOrderStatus.PARTIALLY_COMPLETED;
    }
}
