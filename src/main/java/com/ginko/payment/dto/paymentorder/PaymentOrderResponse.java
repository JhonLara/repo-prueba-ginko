package com.ginko.payment.dto.paymentorder;

import com.ginko.payment.domain.PaymentOrder;
import com.ginko.payment.domain.PaymentOrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentOrderResponse(
        Long id,
        Long providerId,
        String providerName,
        BigDecimal amount,
        String concept,
        LocalDateTime createdAt,
        LocalDateTime dueDate,
        PaymentOrderStatus status
) {

    public static PaymentOrderResponse from(PaymentOrder paymentOrder) {
        return new PaymentOrderResponse(
                paymentOrder.getId(),
                paymentOrder.getProvider().getId(),
                paymentOrder.getProvider().getName(),
                paymentOrder.getAmount(),
                paymentOrder.getConcept(),
                paymentOrder.getCreatedAt(),
                paymentOrder.getDueDate(),
                paymentOrder.getStatus()
        );
    }
}
