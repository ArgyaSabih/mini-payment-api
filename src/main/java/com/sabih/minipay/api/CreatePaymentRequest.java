package com.sabih.minipay.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreatePaymentRequest(
        @NotNull @Positive Long amount,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @Size(max = 64) String reference) {
}
