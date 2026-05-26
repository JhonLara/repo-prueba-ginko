package com.ginko.payment.dto.provider;

import com.ginko.payment.domain.Provider;
import com.ginko.payment.domain.ProviderStatus;

public record ProviderResponse(
        Long id,
        String name,
        String taxIdentificationNumber,
        String email,
        ProviderStatus status
) {

    public static ProviderResponse from(Provider provider) {
        return new ProviderResponse(
                provider.getId(),
                provider.getName(),
                provider.getTaxIdentificationNumber(),
                provider.getEmail(),
                provider.getStatus()
        );
    }
}
