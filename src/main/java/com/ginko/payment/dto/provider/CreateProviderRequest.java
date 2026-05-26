package com.ginko.payment.dto.provider;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProviderRequest(
        @NotBlank @Size(max = 160) String name,
        @NotBlank @Size(max = 40) String taxIdentificationNumber,
        @NotBlank @Email @Size(max = 160) String email
) {
}
