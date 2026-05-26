package com.ginko.payment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_orders")
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 250)
    private String concept;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentOrderStatus status;

    @Version
    private Long version;

    protected PaymentOrder() {
    }

    public PaymentOrder(Provider provider, BigDecimal amount, String concept, LocalDateTime dueDate) {
        this.provider = provider;
        this.amount = amount;
        this.concept = concept;
        this.createdAt = LocalDateTime.now();
        this.dueDate = dueDate == null ? this.createdAt.plusDays(7) : dueDate;
        this.status = PaymentOrderStatus.DRAFT;
    }

    public Long getId() {
        return id;
    }

    public Provider getProvider() {
        return provider;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getConcept() {
        return concept;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public PaymentOrderStatus getStatus() {
        return status;
    }

    public Long getVersion() {
        return version;
    }

    public void transitionTo(PaymentOrderStatus newStatus) {
        boolean validTransition = status == PaymentOrderStatus.DRAFT && newStatus == PaymentOrderStatus.APPROVED
                || status == PaymentOrderStatus.APPROVED && newStatus == PaymentOrderStatus.PAID
                || status == PaymentOrderStatus.APPROVED && newStatus == PaymentOrderStatus.REJECTED;

        if (!validTransition) {
            throw new IllegalStateException("Invalid transition from " + status + " to " + newStatus);
        }

        this.status = newStatus;
    }
}
