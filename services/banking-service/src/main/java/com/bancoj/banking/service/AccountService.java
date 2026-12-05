package com.bancoj.banking.service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bancoj.banking.domain.Account;
import com.bancoj.banking.domain.LedgerEntry;
import com.bancoj.banking.exception.AccountNotFoundException;
import com.bancoj.banking.repository.AccountRepository;
import com.bancoj.banking.repository.LedgerEntryRepository;

@Service
public class AccountService {

	private static final int MAX_ACCOUNT_NUMBER_ATTEMPTS = 10;
	private static final int ACCOUNT_NUMBER_BOUND = 100_000_000;
	private static final String DEFAULT_DEPOSIT_DESCRIPTION = "Simulated deposit";
	private static final SecureRandom RANDOM = new SecureRandom();

	private final AccountRepository accountRepository;
	private final LedgerEntryRepository ledgerEntryRepository;

	public AccountService(
			AccountRepository accountRepository,
			LedgerEntryRepository ledgerEntryRepository
	) {
		this.accountRepository = accountRepository;
		this.ledgerEntryRepository = ledgerEntryRepository;
	}

	@Transactional
	public Account openAccount(String holderName) {
		if (holderName == null || holderName.isBlank()) {
			throw new IllegalArgumentException("Holder name must not be blank");
		}
		String accountNumber = generateUniqueAccountNumber();
		Account account = Account.open(accountNumber, holderName.trim());
		return accountRepository.save(account);
	}

	@Transactional(readOnly = true)
	public Account getAccount(UUID accountId) {
		return accountRepository.findById(accountId)
				.orElseThrow(() -> new AccountNotFoundException(accountId));
	}

	@Transactional(readOnly = true)
	public List<LedgerEntry> getStatement(UUID accountId) {
		if (!accountRepository.existsById(accountId)) {
			throw new AccountNotFoundException(accountId);
		}
		return ledgerEntryRepository.findByAccountIdOrderByCreatedAtDescIdDesc(accountId);
	}

	@Transactional
	public LedgerEntry deposit(UUID accountId, BigDecimal amount, String description) {
		Account account = accountRepository.findById(accountId)
				.orElseThrow(() -> new AccountNotFoundException(accountId));

		account.credit(amount);
		accountRepository.save(account);

		String normalizedDescription = (description == null || description.isBlank())
				? DEFAULT_DEPOSIT_DESCRIPTION
				: description.trim();

		LedgerEntry entry = LedgerEntry.confirmedDeposit(
				account,
				amount,
				account.getBalance(),
				normalizedDescription
		);
		return ledgerEntryRepository.save(entry);
	}

	private String generateUniqueAccountNumber() {
		for (int attempt = 0; attempt < MAX_ACCOUNT_NUMBER_ATTEMPTS; attempt++) {
			String candidate = String.format("%08d", RANDOM.nextInt(ACCOUNT_NUMBER_BOUND));
			if (!accountRepository.existsByAccountNumber(candidate)) {
				return candidate;
			}
		}
		throw new IllegalStateException("Unable to generate a unique account number");
	}
}
