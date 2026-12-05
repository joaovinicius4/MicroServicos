package com.bancoj.banking.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.Immutable;

import com.bancoj.banking.exception.InvalidMonetaryAmountException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Immutable // não gera update para essa entidade
@Table(name = "ledger_entries")
public class LedgerEntry {

	private static final int MONETARY_SCALE = 2;

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "account_id", nullable = false, updatable = false)
	private Account account;

	@Enumerated(EnumType.STRING)
	@Column(name = "type", nullable = false, updatable = false, length = 30)
	private LedgerEntryType type;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, updatable = false, length = 20)
	private LedgerEntryStatus status;

	@Column(name = "amount", nullable = false, updatable = false, precision = 19, scale = 2)
	private BigDecimal amount;

	@Column(name = "balance_after", nullable = false, updatable = false, precision = 19, scale = 2)
	private BigDecimal balanceAfter;

	@Column(name = "description", updatable = false, length = 255)
	private String description;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected LedgerEntry() {
	}

	private LedgerEntry(
			Account account,
			LedgerEntryType type,
			LedgerEntryStatus status,
			BigDecimal amount,
			BigDecimal balanceAfter,
			String description
	) {
		this.account = Objects.requireNonNull(account, "account must not be null");
		this.type = Objects.requireNonNull(type, "type must not be null");
		this.status = Objects.requireNonNull(status, "status must not be null");
		this.amount = normalizePositiveAmount(amount);
		this.balanceAfter = normalizeNonNegativeAmount(balanceAfter);
		this.description = description;
	}

	public static LedgerEntry confirmedDeposit(
			Account account,
			BigDecimal amount,
			BigDecimal balanceAfter,
			String description
	) {
		return new LedgerEntry(
				account,
				LedgerEntryType.DEPOSIT,
				LedgerEntryStatus.CONFIRMED,
				amount,
				balanceAfter,
				description
		);
	}

	@PrePersist
	void onCreate() {
		if (this.createdAt == null) {
			this.createdAt = Instant.now();
		}
	}

	private static BigDecimal normalizePositiveAmount(BigDecimal value) {
		if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
			throw new InvalidMonetaryAmountException("Entry amount must be greater than zero");
		}
		if (value.stripTrailingZeros().scale() > MONETARY_SCALE) {
			throw new InvalidMonetaryAmountException("Entry amount must have at most 2 decimal places");
		}
		return value.setScale(MONETARY_SCALE, RoundingMode.UNNECESSARY);
	}

	private static BigDecimal normalizeNonNegativeAmount(BigDecimal value) {
		if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
			throw new InvalidMonetaryAmountException("Balance after entry must not be negative");
		}
		if (value.stripTrailingZeros().scale() > MONETARY_SCALE) {
			throw new InvalidMonetaryAmountException("Balance after entry must have at most 2 decimal places");
		}
		return value.setScale(MONETARY_SCALE, RoundingMode.UNNECESSARY);
	}

	public UUID getId() {
		return id;
	}
	public Account getAccount() {
		return account;
	}
	public LedgerEntryType getType() {
		return type;
	}
	public LedgerEntryStatus getStatus() {
		return status;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public BigDecimal getBalanceAfter() {
		return balanceAfter;
	}
	public String getDescription() {
		return description;
	}
	public Instant getCreatedAt() {
		return createdAt;
	}
}
