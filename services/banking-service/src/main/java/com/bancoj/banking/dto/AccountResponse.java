package com.bancoj.banking.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import com.bancoj.banking.domain.Account;
import com.bancoj.banking.domain.AccountStatus;

public record AccountResponse(
		UUID id,
		String accountNumber,
		String holderName,
		String currency,
		BigDecimal balance,
		AccountStatus status,
		Instant createdAt,
		Instant updatedAt
) {
	public static AccountResponse from(Account account) {
		return new AccountResponse(
				account.getId(),
				account.getAccountNumber(),
				account.getHolderName(),
				account.getCurrency(),
				account.getBalance(),
				account.getStatus(),
				account.getCreatedAt(),
				account.getUpdatedAt()
		);
	}
}
