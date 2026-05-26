package com.ginko.payment.repository;

import com.ginko.payment.domain.Provider;
import com.ginko.payment.domain.ProviderStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderRepository extends JpaRepository<Provider, Long> {

    boolean existsByTaxIdentificationNumber(String taxIdentificationNumber);

    boolean existsByTaxIdentificationNumberAndIdNot(String taxIdentificationNumber, Long id);

    Optional<Provider> findByTaxIdentificationNumber(String taxIdentificationNumber);

    Page<Provider> findByStatus(ProviderStatus status, Pageable pageable);
}
