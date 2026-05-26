package com.ginko.payment.dto.provider;

import com.ginko.payment.domain.ProviderStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeProviderStatusRequest(@NotNull ProviderStatus status) {
}
