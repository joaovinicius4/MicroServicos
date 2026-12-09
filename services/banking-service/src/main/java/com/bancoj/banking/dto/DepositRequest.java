package com.bancoj.banking.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DepositRequest(
		@NotNull(message = "Deposit amount is required")
		@DecimalMin(value = "0.01", message = "Deposit amount must be greater than zero")
		@Digits(integer = 17, fraction = 2, message = "Deposit amount must have at most 2 decimal places")
		BigDecimal amount,

		@Size(max = 255, message = "Description must have at most 255 characters")
		String description
) {
}
