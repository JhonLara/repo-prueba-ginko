package com.ginko.payment.dto.paymentorder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaidTotalReportResponse(
        Long providerId,
        LocalDateTime from,
        LocalDateTime to,
        BigDecimal totalPaid
) {
}
