package com.ginko.payment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ginko.payment.domain.PaymentOrder;
import com.ginko.payment.domain.PaymentOrderStatus;
import com.ginko.payment.domain.Provider;
import com.ginko.payment.domain.ProviderStatus;
import com.ginko.payment.dto.paymentorder.CreatePaymentOrderRequest;
import com.ginko.payment.exception.BusinessRuleException;
import com.ginko.payment.repository.IdempotencyRecordRepository;
import com.ginko.payment.repository.PaymentOrderRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PaymentOrderServiceTest {

    private final PaymentOrderRepository paymentOrderRepository = mock(PaymentOrderRepository.class);
    private final IdempotencyRecordRepository idempotencyRecordRepository = mock(IdempotencyRecordRepository.class);
    private final ProviderService providerService = mock(ProviderService.class);
    private final PaymentOrderService paymentOrderService = new PaymentOrderService(
            paymentOrderRepository,
            idempotencyRecordRepository,
            providerService
    );

    @Test
    void shouldCreatePaymentOrderForActiveProvider() {
        Provider provider = new Provider("Proveedor", "900", "test@ginko.com", ProviderStatus.ACTIVE);
        CreatePaymentOrderRequest request = new CreatePaymentOrderRequest(1L, BigDecimal.valueOf(1000), "Servicios", null);

        when(providerService.getProvider(1L)).thenReturn(provider);
        when(paymentOrderRepository.save(org.mockito.ArgumentMatchers.any(PaymentOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = paymentOrderService.create(request, null);

        assertThat(response.amount()).isEqualByComparingTo("1000");
        assertThat(response.concept()).isEqualTo("Servicios");
        assertThat(response.status()).isEqualTo(PaymentOrderStatus.DRAFT);
        verify(paymentOrderRepository).save(org.mockito.ArgumentMatchers.any(PaymentOrder.class));
    }

    @Test
    void shouldRejectPaymentOrderForInactiveProvider() {
        Provider provider = new Provider("Proveedor", "900", "test@ginko.com", ProviderStatus.INACTIVE);
        CreatePaymentOrderRequest request = new CreatePaymentOrderRequest(1L, BigDecimal.valueOf(1000), "Servicios", null);

        when(providerService.getProvider(1L)).thenReturn(provider);

        assertThatThrownBy(() -> paymentOrderService.create(request, null))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Payment orders can only be created for active providers");
    }

    @Test
    void shouldApproveDraftPaymentOrder() {
        Provider provider = new Provider("Proveedor", "900", "test@ginko.com", ProviderStatus.ACTIVE);
        PaymentOrder paymentOrder = new PaymentOrder(provider, BigDecimal.valueOf(1000), "Servicios", null);

        when(paymentOrderRepository.findById(1L)).thenReturn(Optional.of(paymentOrder));

        var response = paymentOrderService.transition(1L, PaymentOrderStatus.APPROVED);

        assertThat(response.status()).isEqualTo(PaymentOrderStatus.APPROVED);
    }

    @Test
    void shouldRejectInvalidTransition() {
        Provider provider = new Provider("Proveedor", "900", "test@ginko.com", ProviderStatus.ACTIVE);
        PaymentOrder paymentOrder = new PaymentOrder(provider, BigDecimal.valueOf(1000), "Servicios", null);

        when(paymentOrderRepository.findById(1L)).thenReturn(Optional.of(paymentOrder));

        assertThatThrownBy(() -> paymentOrderService.transition(1L, PaymentOrderStatus.PAID))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Invalid transition from DRAFT to PAID");
    }
}
