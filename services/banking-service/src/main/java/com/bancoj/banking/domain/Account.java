package com.bancoj.banking.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.bancoj.banking.exception.AccountBlockedException;
import com.bancoj.banking.exception.InvalidMonetaryAmountException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "accounts")
public class Account {

	public static final String DEFAULT_CURRENCY = "BRL";
	private static final int MONETARY_SCALE = 2;

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	@Column(name = "account_number", nullable = false, unique = true, length = 20)
	private String accountNumber;
	@Column(name = "holder_name", nullable = false, length = 120)
	private String holderName;
	@Column(name = "currency", nullable = false, length = 3)
	private String currency;
	@Column(name = "balance", nullable = false, precision = 19, scale = 2)
	private BigDecimal balance;
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private AccountStatus status;
	@Version
	@Column(name = "version", nullable = false)
	private Long version;
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Account() {
	}

	private Account(String accountNumber, String holderName) {
		this.accountNumber = Objects.requireNonNull(accountNumber, "accountNumber must not be null");
		this.holderName = Objects.requireNonNull(holderName, "holderName must not be null");
		this.currency = DEFAULT_CURRENCY;
		this.balance = BigDecimal.ZERO.setScale(MONETARY_SCALE, RoundingMode.UNNECESSARY);
		this.status = AccountStatus.ACTIVE;
	}

	public static Account open(String accountNumber, String holderName) {
		return new Account(accountNumber, holderName);
	}

	public void credit(BigDecimal amount) {
		if (isBlocked()) {
			throw new AccountBlockedException(this.id);
		}
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new InvalidMonetaryAmountException("Deposit amount must be greater than zero");
		}
		BigDecimal normalizedAmount = normalizeAmount(amount);
		this.balance = this.balance.add(normalizedAmount).setScale(MONETARY_SCALE, RoundingMode.UNNECESSARY);
		this.updatedAt = Instant.now();
	}

	public boolean isBlocked() {
		return this.status == AccountStatus.BLOCKED;
	}

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		if (this.createdAt == null) {
			this.createdAt = now;
		}
		this.updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		this.updatedAt = Instant.now();
	}

	private static BigDecimal normalizeAmount(BigDecimal amount) {
		if (amount.stripTrailingZeros().scale() > MONETARY_SCALE) {
			throw new InvalidMonetaryAmountException("Monetary amount must have at most 2 decimal places");
		}
		return amount.setScale(MONETARY_SCALE, RoundingMode.UNNECESSARY);
	}

	public UUID getId() {
		return id;
	}
	public String getAccountNumber() {
		return accountNumber;
	}
	public String getHolderName() {
		return holderName;
	}
	public String getCurrency() {
		return currency;
	}
	public BigDecimal getBalance() {
		return balance;
	}
	public AccountStatus getStatus() {
		return status;
	}
	public Long getVersion() {
		return version;
	}
	public Instant getCreatedAt() {
		return createdAt;
	}
	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
