package com.garfield5.orders;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
        @NotBlank @Size(max = 64)
        @Pattern(regexp = "[^\\x00]*", message = "must not contain the NUL character")
        String productCode,
        @NotNull @Positive Integer quantity) {
}
