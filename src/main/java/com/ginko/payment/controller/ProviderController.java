package com.ginko.payment.controller;

import com.ginko.payment.domain.ProviderStatus;
import com.ginko.payment.dto.provider.ChangeProviderStatusRequest;
import com.ginko.payment.dto.provider.CreateProviderRequest;
import com.ginko.payment.dto.provider.ProviderResponse;
import com.ginko.payment.dto.provider.UpdateProviderRequest;
import com.ginko.payment.service.ProviderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/providers")
public class ProviderController {

    private final ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProviderResponse create(@Valid @RequestBody CreateProviderRequest request) {
        return providerService.create(request);
    }

    @GetMapping
    public Page<ProviderResponse> list(@RequestParam(required = false) ProviderStatus status, Pageable pageable) {
        return providerService.list(status, pageable);
    }

    @GetMapping("/{id}")
    public ProviderResponse findById(@PathVariable Long id) {
        return providerService.findById(id);
    }

    @PutMapping("/{id}")
    public ProviderResponse update(@PathVariable Long id, @Valid @RequestBody UpdateProviderRequest request) {
        return providerService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public ProviderResponse changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeProviderStatusRequest request
    ) {
        return providerService.changeStatus(id, request.status());
    }
}
