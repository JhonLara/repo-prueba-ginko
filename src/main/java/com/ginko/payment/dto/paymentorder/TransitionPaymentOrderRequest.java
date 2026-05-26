package com.ginko.payment.dto.paymentorder;

import com.ginko.payment.domain.PaymentOrderStatus;
import jakarta.validation.constraints.NotNull;

public record TransitionPaymentOrderRequest(@NotNull PaymentOrderStatus status) {
}
