package com.ginko.payment.service;

import com.ginko.payment.domain.IdempotencyRecord;
import com.ginko.payment.domain.PaymentOrder;
import com.ginko.payment.domain.PaymentOrderStatus;
import com.ginko.payment.domain.Provider;
import com.ginko.payment.domain.ProviderStatus;
import com.ginko.payment.dto.paymentorder.CreatePaymentOrderRequest;
import com.ginko.payment.dto.paymentorder.PaidTotalReportResponse;
import com.ginko.payment.dto.paymentorder.PaymentOrderResponse;
import com.ginko.payment.exception.BusinessRuleException;
import com.ginko.payment.exception.NotFoundException;
import com.ginko.payment.repository.IdempotencyRecordRepository;
import com.ginko.payment.repository.PaymentOrderRepository;
import java.time.LocalDateTime;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentOrderService {

    private final PaymentOrderRepository paymentOrderRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final ProviderService providerService;

    public PaymentOrderService(
            PaymentOrderRepository paymentOrderRepository,
            IdempotencyRecordRepository idempotencyRecordRepository,
            ProviderService providerService
    ) {
        this.paymentOrderRepository = paymentOrderRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.providerService = providerService;
    }

    @Transactional
    public PaymentOrderResponse create(CreatePaymentOrderRequest request, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existingRecord = idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey);

            if (existingRecord.isPresent()) {
                return findById(existingRecord.get().getResourceId());
            }
        }

        Provider provider = providerService.getProvider(request.providerId());

        if (provider.getStatus() != ProviderStatus.ACTIVE) {
            throw new BusinessRuleException("Payment orders can only be created for active providers");
        }

        PaymentOrder paymentOrder = new PaymentOrder(provider, request.amount(), request.concept(), request.dueDate());
        PaymentOrder savedPaymentOrder = paymentOrderRepository.save(paymentOrder);

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            try {
                idempotencyRecordRepository.save(new IdempotencyRecord(idempotencyKey, "PAYMENT_ORDER", savedPaymentOrder.getId()));
            } catch (DataIntegrityViolationException exception) {
                return idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey)
                        .map(record -> findById(record.getResourceId()))
                        .orElseGet(() -> PaymentOrderResponse.from(savedPaymentOrder));
            }
        }

        return PaymentOrderResponse.from(savedPaymentOrder);
    }

    @Transactional(readOnly = true)
    public Page<PaymentOrderResponse> list(PaymentOrderStatus status, Long providerId, Pageable pageable) {
        Page<PaymentOrder> paymentOrders;

        if (status != null && providerId != null) {
            paymentOrders = paymentOrderRepository.findByStatusAndProviderId(status, providerId, pageable);
        } else if (status != null) {
            paymentOrders = paymentOrderRepository.findByStatus(status, pageable);
        } else if (providerId != null) {
            paymentOrders = paymentOrderRepository.findByProviderId(providerId, pageable);
        } else {
            paymentOrders = paymentOrderRepository.findAll(pageable);
        }

        return paymentOrders.map(PaymentOrderResponse::from);
    }

    @Transactional(readOnly = true)
    public PaymentOrderResponse findById(Long id) {
        return PaymentOrderResponse.from(getPaymentOrder(id));
    }

    @Transactional(readOnly = true)
    public Page<PaymentOrderResponse> findDueSoon(int days, Pageable pageable) {
        LocalDateTime from = LocalDateTime.now();
        LocalDateTime to = from.plusDays(days);
        return paymentOrderRepository.findDueSoon(from, to, pageable).map(PaymentOrderResponse::from);
    }

    @Transactional
    public PaymentOrderResponse transition(Long id, PaymentOrderStatus status) {
        PaymentOrder paymentOrder = getPaymentOrder(id);

        try {
            paymentOrder.transitionTo(status);
        } catch (IllegalStateException exception) {
            throw new BusinessRuleException(exception.getMessage());
        }

        return PaymentOrderResponse.from(paymentOrder);
    }

    @Transactional(readOnly = true)
    public PaidTotalReportResponse paidTotalReport(Long providerId, LocalDateTime from, LocalDateTime to) {
        providerService.getProvider(providerId);
        return new PaidTotalReportResponse(
                providerId,
                from,
                to,
                paymentOrderRepository.sumPaidAmountByProviderAndCreatedAtBetween(providerId, from, to)
        );
    }

    private PaymentOrder getPaymentOrder(Long id) {
        return paymentOrderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Payment order not found with id " + id));
    }
}
