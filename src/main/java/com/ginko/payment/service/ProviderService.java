package com.ginko.payment.service;

import com.ginko.payment.domain.Provider;
import com.ginko.payment.domain.ProviderStatus;
import com.ginko.payment.dto.provider.CreateProviderRequest;
import com.ginko.payment.dto.provider.ProviderResponse;
import com.ginko.payment.dto.provider.UpdateProviderRequest;
import com.ginko.payment.exception.ConflictException;
import com.ginko.payment.exception.NotFoundException;
import com.ginko.payment.repository.ProviderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProviderService {

    private final ProviderRepository providerRepository;

    public ProviderService(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    @Transactional
    public ProviderResponse create(CreateProviderRequest request) {
        if (providerRepository.existsByTaxIdentificationNumber(request.taxIdentificationNumber())) {
            throw new ConflictException("Provider tax identification number already exists");
        }

        Provider provider = new Provider(
                request.name(),
                request.taxIdentificationNumber(),
                request.email(),
                ProviderStatus.ACTIVE
        );

        return ProviderResponse.from(providerRepository.save(provider));
    }

    @Transactional(readOnly = true)
    public Page<ProviderResponse> list(ProviderStatus status, Pageable pageable) {
        Page<Provider> providers = status == null
                ? providerRepository.findAll(pageable)
                : providerRepository.findByStatus(status, pageable);

        return providers.map(ProviderResponse::from);
    }

    @Transactional(readOnly = true)
    public ProviderResponse findById(Long id) {
        return ProviderResponse.from(getProvider(id));
    }

    @Transactional
    public ProviderResponse update(Long id, UpdateProviderRequest request) {
        Provider provider = getProvider(id);

        if (providerRepository.existsByTaxIdentificationNumberAndIdNot(request.taxIdentificationNumber(), id)) {
            throw new ConflictException("Provider tax identification number already exists");
        }

        provider.update(request.name(), request.taxIdentificationNumber(), request.email());
        return ProviderResponse.from(provider);
    }

    @Transactional
    public ProviderResponse changeStatus(Long id, ProviderStatus status) {
        Provider provider = getProvider(id);
        provider.changeStatus(status);
        return ProviderResponse.from(provider);
    }

    @Transactional(readOnly = true)
    public Provider getProvider(Long id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Provider not found with id " + id));
    }
}
