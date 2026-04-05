package com.example.orderservice.service;

import com.example.orderservice.domain.GlobalOrderStatus;
import com.example.orderservice.domain.SubOrderStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalOrderStateCalculatorTest {

    @Test
    void should_return_PENDING_when_list_is_empty() {
        assertThat(GlobalOrderStateCalculator.calculate(List.of()))
                .isEqualTo(GlobalOrderStatus.PENDING);
    }

    @Test
    void should_return_PENDING_when_all_pending() {
        assertThat(GlobalOrderStateCalculator.calculate(List.of(SubOrderStatus.PENDING)))
                .isEqualTo(GlobalOrderStatus.PENDING);
    }

    @Test
    void should_return_PENDING_when_any_is_still_pending() {
        assertThat(GlobalOrderStateCalculator.calculate(List.of(SubOrderStatus.PENDING, SubOrderStatus.SUCCESS)))
                .isEqualTo(GlobalOrderStatus.PENDING);
        assertThat(GlobalOrderStateCalculator.calculate(List.of(SubOrderStatus.PENDING, SubOrderStatus.FAILED)))
                .isEqualTo(GlobalOrderStatus.PENDING);
    }

    @Test
    void should_return_COMPLETED_when_all_success() {
        assertThat(GlobalOrderStateCalculator.calculate(List.of(SubOrderStatus.SUCCESS)))
                .isEqualTo(GlobalOrderStatus.COMPLETED);
        assertThat(GlobalOrderStateCalculator.calculate(List.of(SubOrderStatus.SUCCESS, SubOrderStatus.SUCCESS)))
                .isEqualTo(GlobalOrderStatus.COMPLETED);
    }

    @Test
    void should_return_FAILED_when_all_failed() {
        assertThat(GlobalOrderStateCalculator.calculate(List.of(SubOrderStatus.FAILED)))
                .isEqualTo(GlobalOrderStatus.FAILED);
        assertThat(GlobalOrderStateCalculator.calculate(List.of(SubOrderStatus.FAILED, SubOrderStatus.FAILED)))
                .isEqualTo(GlobalOrderStatus.FAILED);
    }

    @Test
    void should_return_PARTIALLY_COMPLETED_on_mixed_results() {
        assertThat(GlobalOrderStateCalculator.calculate(List.of(SubOrderStatus.SUCCESS, SubOrderStatus.FAILED)))
                .isEqualTo(GlobalOrderStatus.PARTIALLY_COMPLETED);
    }
}
