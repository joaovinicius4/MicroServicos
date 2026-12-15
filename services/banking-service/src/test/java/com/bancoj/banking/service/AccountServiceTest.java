package com.bancoj.banking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.bancoj.banking.domain.Account;
import com.bancoj.banking.domain.AccountStatus;
import com.bancoj.banking.domain.LedgerEntry;
import com.bancoj.banking.domain.LedgerEntryStatus;
import com.bancoj.banking.domain.LedgerEntryType;
import com.bancoj.banking.exception.AccountBlockedException;
import com.bancoj.banking.exception.AccountNotFoundException;
import com.bancoj.banking.exception.InvalidMonetaryAmountException;
import com.bancoj.banking.repository.AccountRepository;
import com.bancoj.banking.repository.LedgerEntryRepository;

/
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

	// Dublês (mocks) dos repositórios: simulam o banco em memória
	@Mock
	private AccountRepository accountRepository;
	@Mock
	private LedgerEntryRepository ledgerEntryRepository;
	// Serviço real recebendo os dois mocks acima no construtor
	@InjectMocks
	private AccountService accountService;

	@Test
	void openAccountCreatesActiveAccountWithZeroBalanceAndTrimmedHolderName() {
		// Arrange: finge que o número sorteado está livre (false) e que save() devolve a própria conta
		when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
		when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

		// Act: executa a abertura de conta com espaços extras nas pontas
		Account account = accountService.openAccount("  Maria Silva  ");

		// Assert: confere nome limpo (trim), 8 dígitos, BRL, saldo 0.00 (escala 2), ACTIVE e chamada ao save()
		assertThat(account.getHolderName()).isEqualTo("Maria Silva");
		assertThat(account.getAccountNumber()).matches("\\d{8}");
		assertThat(account.getCurrency()).isEqualTo("BRL");
		assertThat(account.getBalance()).isEqualByComparingTo("0.00");
		assertThat(account.getBalance().scale()).isEqualTo(2);
		assertThat(account.getStatus()).isEqualTo(AccountStatus.ACTIVE);
		verify(accountRepository).save(account);
	}

	@Test
	void openAccountRejectsBlankHolderName() {
		// Deve rejeitar nome vazio/espaços antes mesmo de consultar ou salvar no banco
		assertThatThrownBy(() -> accountService.openAccount("   "))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Holder name");

		verifyNoInteractions(accountRepository, ledgerEntryRepository);
	}

	@Test
	void getAccountThrowsWhenAccountDoesNotExist() {
		// Simula conta não encontrada no banco (Optional.empty)
		UUID accountId = UUID.randomUUID();
		when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> accountService.getAccount(accountId))
				.isInstanceOf(AccountNotFoundException.class);
	}

	@Test
	void getStatementReturnsEntriesWhenAccountExists() {
		// Arrange: conta existe e o repositório devolve 1 lançamento no extrato
		UUID accountId = UUID.randomUUID();
		Account account = Account.open("12345678", "Maria Silva");
		LedgerEntry entry = LedgerEntry.confirmedDeposit(
				account,
				new BigDecimal("50.00"),
				new BigDecimal("50.00"),
				"Initial deposit"
		);
		when(accountRepository.existsById(accountId)).thenReturn(true);
		when(ledgerEntryRepository.findByAccountIdOrderByCreatedAtDescIdDesc(accountId))
				.thenReturn(List.of(entry));

		// Act + Assert: retorna exatamente os lançamentos devolvidos pelo repositório
		List<LedgerEntry> statement = accountService.getStatement(accountId);
		assertThat(statement).containsExactly(entry);
	}

	@Test
	void getStatementThrowsWhenAccountDoesNotExist() {
		// Se a conta não existe, falha logo e nem consulta a tabela de lançamentos
		UUID accountId = UUID.randomUUID();
		when(accountRepository.existsById(accountId)).thenReturn(false);

		assertThatThrownBy(() -> accountService.getStatement(accountId))
				.isInstanceOf(AccountNotFoundException.class);

		verifyNoInteractions(ledgerEntryRepository);
	}

	@Test
	void depositCreditsAccountAndCreatesConfirmedLedgerEntry() {
		// Arrange: conta existente em memória (id definido via ReflectionTestUtils pois não há setter)
		UUID accountId = UUID.randomUUID();
		Account account = Account.open("12345678", "Maria Silva");
		ReflectionTestUtils.setField(account, "id", accountId);

		when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
		when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(ledgerEntryRepository.save(any(LedgerEntry.class))).thenAnswer(invocation -> invocation.getArgument(0));

		// Act: depósito válido com descrição em branco (deve assumir "Simulated deposit")
		LedgerEntry entry = accountService.deposit(accountId, new BigDecimal("150.50"), "  ");

		// Assert: saldo atualizado, lançamento confirmado criado e ambos salvos
		assertThat(account.getBalance()).isEqualByComparingTo("150.50");
		assertThat(entry.getType()).isEqualTo(LedgerEntryType.DEPOSIT);
		assertThat(entry.getStatus()).isEqualTo(LedgerEntryStatus.CONFIRMED);
		assertThat(entry.getAmount()).isEqualByComparingTo("150.50");
		assertThat(entry.getBalanceAfter()).isEqualByComparingTo("150.50");
		assertThat(entry.getDescription()).isEqualTo("Simulated deposit");
		verify(accountRepository).save(account);
		verify(ledgerEntryRepository).save(entry);
	}

	@Test
	void depositThrowsWhenAccountDoesNotExist() {
		// Depósito em conta inexistente deve falhar sem salvar nada
		UUID accountId = UUID.randomUUID();
		when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> accountService.deposit(accountId, new BigDecimal("10.00"), "Pix"))
				.isInstanceOf(AccountNotFoundException.class);

		verify(accountRepository, never()).save(any());
		verifyNoInteractions(ledgerEntryRepository);
	}

	@Test
	void depositThrowsWhenAccountIsBlocked() {
		// Simula conta bloqueada sem expor setStatus() público na entidade Account
		UUID accountId = UUID.randomUUID();
		Account account = Account.open("12345678", "Maria Silva");
		ReflectionTestUtils.setField(account, "id", accountId);
		ReflectionTestUtils.setField(account, "status", AccountStatus.BLOCKED);

		when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

		assertThatThrownBy(() -> accountService.deposit(accountId, new BigDecimal("10.00"), "Pix"))
				.isInstanceOf(AccountBlockedException.class);

		assertThat(account.getBalance()).isEqualByComparingTo("0.00");
		verify(accountRepository, never()).save(any());
		verifyNoInteractions(ledgerEntryRepository);
	}

	// Roda o mesmo teste 4 vezes: zero, zero com casas decimais, negativo e mais de 2 casas decimais
	@ParameterizedTest
	@ValueSource(strings = { "0", "0.00", "-10.00", "10.123" })
	void depositThrowsWhenAmountIsInvalid(String rawAmount) {
		UUID accountId = UUID.randomUUID();
		Account account = Account.open("12345678", "Maria Silva");
		ReflectionTestUtils.setField(account, "id", accountId);

		when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

		assertThatThrownBy(() -> accountService.deposit(accountId, new BigDecimal(rawAmount), "Invalid"))
				.isInstanceOf(InvalidMonetaryAmountException.class);

		assertThat(account.getBalance()).isEqualByComparingTo("0.00");
		verify(accountRepository, never()).save(any());
		verifyNoInteractions(ledgerEntryRepository);
	}
}
