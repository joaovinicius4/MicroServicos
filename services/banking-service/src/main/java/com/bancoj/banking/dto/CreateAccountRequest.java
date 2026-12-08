package com.bancoj.banking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
		@NotBlank(message = "Holder name must not be blank")
		@Size(max = 120, message = "Holder name must have at most 120 characters")
		String holderName
) {
}
