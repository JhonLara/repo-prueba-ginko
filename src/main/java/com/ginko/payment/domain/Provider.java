package com.ginko.payment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "providers")
public class Provider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, unique = true, length = 40)
    private String taxIdentificationNumber;

    @Column(nullable = false, length = 160)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProviderStatus status;

    protected Provider() {
    }

    public Provider(String name, String taxIdentificationNumber, String email, ProviderStatus status) {
        this.name = name;
        this.taxIdentificationNumber = taxIdentificationNumber;
        this.email = email;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTaxIdentificationNumber() {
        return taxIdentificationNumber;
    }

    public String getEmail() {
        return email;
    }

    public ProviderStatus getStatus() {
        return status;
    }

    public void update(String name, String taxIdentificationNumber, String email) {
        this.name = name;
        this.taxIdentificationNumber = taxIdentificationNumber;
        this.email = email;
    }

    public void changeStatus(ProviderStatus status) {
        this.status = status;
    }
}
