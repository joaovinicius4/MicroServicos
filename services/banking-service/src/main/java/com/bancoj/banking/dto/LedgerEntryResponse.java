package com.bancoj.banking.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.bancoj.banking.domain.LedgerEntry;
import com.bancoj.banking.domain.LedgerEntryStatus;
import com.bancoj.banking.domain.LedgerEntryType;

public record LedgerEntryResponse(
		UUID id,
		UUID accountId,
		LedgerEntryType type,
		LedgerEntryStatus status,
		BigDecimal amount,
		BigDecimal balanceAfter,
		String description,
		Instant createdAt
) {
	public static LedgerEntryResponse from(UUID accountId, LedgerEntry entry) {
		return new LedgerEntryResponse(
				entry.getId(),
				accountId,
				entry.getType(),
				entry.getStatus(),
				entry.getAmount(),
				entry.getBalanceAfter(),
				entry.getDescription(),
				entry.getCreatedAt()
		);
	}
}
