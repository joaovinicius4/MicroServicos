package com.bancoj.banking.config;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.bancoj.banking.domain.Account;
import com.bancoj.banking.repository.AccountRepository;
import com.bancoj.banking.service.AccountService;


@Component
@ConditionalOnProperty(name = "banking.demo.seed.enabled", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
	private final AccountRepository accountRepository;
	private final AccountService accountService;

	public DemoDataSeeder(AccountRepository accountRepository, AccountService accountService) {
		this.accountRepository = accountRepository;
		this.accountService = accountService;
	}

	@Override
	public void run(ApplicationArguments args) {
		// Idempotência: se já existem contas no banco, não cria dados duplicados
		if (accountRepository.count() > 0) {
			log.info("Demo seed skipped: database already contains accounts");
			return;
		}

		Account alice = accountService.openAccount("Alice Demo");
		accountService.deposit(alice.getId(), new BigDecimal("500.00"), "Initial demo deposit");
		accountService.deposit(alice.getId(), new BigDecimal("150.00"), "Salary bonus");

		Account bruno = accountService.openAccount("Bruno Demo");
		accountService.deposit(bruno.getId(), new BigDecimal("250.00"), "Initial demo deposit");

		log.info(
				"Demo seed loaded: Alice Demo (id={}, number={}, balance=650.00) and Bruno Demo (id={}, number={}, balance=250.00)",
				alice.getId(), alice.getAccountNumber(),
				bruno.getId(), bruno.getAccountNumber()
		);
	}
}
