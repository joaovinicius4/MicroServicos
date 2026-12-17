package com.bancoj.banking.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.test.util.ReflectionTestUtils;

import com.bancoj.banking.domain.Account;
import com.bancoj.banking.repository.AccountRepository;
import com.bancoj.banking.service.AccountService;

@ExtendWith(MockitoExtension.class)
class DemoDataSeederTest {

	@Mock
	private AccountRepository accountRepository;
	@Mock
	private AccountService accountService;
	@InjectMocks
	private DemoDataSeeder demoDataSeeder;

	@Test
	void runSkipsSeedWhenAccountsAlreadyExist() {
		when(accountRepository.count()).thenReturn(2L);
		demoDataSeeder.run(new DefaultApplicationArguments());
		verifyNoInteractions(accountService);
	}

	@Test
	void runCreatesDemoAccountsAndDepositsWhenDatabaseIsEmpty() {
		Account alice = Account.open("11111111", "Alice Demo");
		UUID aliceId = UUID.randomUUID();
		ReflectionTestUtils.setField(alice, "id", aliceId);

		Account bruno = Account.open("22222222", "Bruno Demo");
		UUID brunoId = UUID.randomUUID();
		ReflectionTestUtils.setField(bruno, "id", brunoId);

		when(accountRepository.count()).thenReturn(0L);
		when(accountService.openAccount("Alice Demo")).thenReturn(alice);
		when(accountService.openAccount("Bruno Demo")).thenReturn(bruno);

		demoDataSeeder.run(new DefaultApplicationArguments());

		verify(accountService).openAccount("Alice Demo");
		verify(accountService).deposit(eq(aliceId), eq(new BigDecimal("500.00")), any());
		verify(accountService).deposit(eq(aliceId), eq(new BigDecimal("150.00")), any());
		verify(accountService).openAccount("Bruno Demo");
		verify(accountService).deposit(eq(brunoId), eq(new BigDecimal("250.00")), any());
	}
}
