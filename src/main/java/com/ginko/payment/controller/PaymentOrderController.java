package com.ginko.payment.controller;

import com.ginko.payment.domain.PaymentOrderStatus;
import com.ginko.payment.dto.paymentorder.CreatePaymentOrderRequest;
import com.ginko.payment.dto.paymentorder.PaidTotalReportResponse;
import com.ginko.payment.dto.paymentorder.PaymentOrderResponse;
import com.ginko.payment.dto.paymentorder.TransitionPaymentOrderRequest;
import com.ginko.payment.service.PaymentOrderService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment-orders")
public class PaymentOrderController {

    private final PaymentOrderService paymentOrderService;

    public PaymentOrderController(PaymentOrderService paymentOrderService) {
        this.paymentOrderService = paymentOrderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentOrderResponse create(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody CreatePaymentOrderRequest request
    ) {
        return paymentOrderService.create(request, idempotencyKey);
    }

    @GetMapping
    public Page<PaymentOrderResponse> list(
            @RequestParam(required = false) PaymentOrderStatus status,
            @RequestParam(required = false) Long providerId,
            Pageable pageable
    ) {
        return paymentOrderService.list(status, providerId, pageable);
    }

    @GetMapping("/{id}")
    public PaymentOrderResponse findById(@PathVariable Long id) {
        return paymentOrderService.findById(id);
    }

    @GetMapping("/due-soon")
    public Page<PaymentOrderResponse> findDueSoon(
            @RequestParam(defaultValue = "3") int days,
            Pageable pageable
    ) {
        return paymentOrderService.findDueSoon(days, pageable);
    }

    @PatchMapping("/{id}/status")
    public PaymentOrderResponse transition(
            @PathVariable Long id,
            @Valid @RequestBody TransitionPaymentOrderRequest request
    ) {
        return paymentOrderService.transition(id, request.status());
    }

    @GetMapping("/reports/paid-total")
    public PaidTotalReportResponse paidTotalReport(
            @RequestParam Long providerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return paymentOrderService.paidTotalReport(providerId, from, to);
    }
}
