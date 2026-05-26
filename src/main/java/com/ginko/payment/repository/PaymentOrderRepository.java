package com.ginko.payment.repository;

import com.ginko.payment.domain.PaymentOrder;
import com.ginko.payment.domain.PaymentOrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    Page<PaymentOrder> findByStatus(PaymentOrderStatus status, Pageable pageable);

    Page<PaymentOrder> findByProviderId(Long providerId, Pageable pageable);

    Page<PaymentOrder> findByStatusAndProviderId(PaymentOrderStatus status, Long providerId, Pageable pageable);

    @Query("""
            select po
            from PaymentOrder po
            where po.status in (com.ginko.payment.domain.PaymentOrderStatus.DRAFT, com.ginko.payment.domain.PaymentOrderStatus.APPROVED)
              and po.dueDate between :from and :to
            """)
    Page<PaymentOrder> findDueSoon(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );

    @Query("""
            select coalesce(sum(po.amount), 0)
            from PaymentOrder po
            where po.provider.id = :providerId
              and po.status = com.ginko.payment.domain.PaymentOrderStatus.PAID
              and po.createdAt between :from and :to
            """)
    BigDecimal sumPaidAmountByProviderAndCreatedAtBetween(
            @Param("providerId") Long providerId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}
