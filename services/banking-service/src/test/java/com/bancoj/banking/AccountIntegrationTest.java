package com.bancoj.banking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bancoj.banking.domain.Account;
import com.bancoj.banking.domain.LedgerEntry;
import com.bancoj.banking.repository.LedgerEntryRepository;
import com.bancoj.banking.service.AccountService;
import com.jayway.jsonpath.JsonPath;

// Sobe o Spring Boot completo conectado a um PostgreSQL 17 real no Docker (Testcontainers)
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class AccountIntegrationTest {

	// Cliente HTTP em memória para chamar nossos endpoints sem subir servidor externo
	@Autowired
	private MockMvc mockMvc;

	// Permite rodar SQL direto no Postgres do teste (ex.: simular conta bloqueada)
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private AccountService accountService;

	// Spy envolve o repositório real: funciona normal no Postgres, mas permite simular falha em 1 teste
	@MockitoSpyBean
	private LedgerEntryRepository ledgerEntryRepository;

	@Test
	void shouldOpenAccountDepositAndQueryBalanceAndStatement() throws Exception {
		// 1. Abrir conta (POST /accounts)
		String createResponse = mockMvc.perform(post("/accounts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"holderName": "Maria Silva"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.holderName").value("Maria Silva"))
				.andExpect(jsonPath("$.currency").value("BRL"))
				.andExpect(jsonPath("$.balance").value(0.00))
				.andExpect(jsonPath("$.status").value("ACTIVE"))
				.andReturn()
				.getResponse()
				.getContentAsString();

		String accountId = JsonPath.read(createResponse, "$.id");

		// 2. Depositar R$ 100,50 (POST /accounts/{id}/deposits)
		mockMvc.perform(post("/accounts/{id}/deposits", accountId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
							 	{"amount": 100.50, "description": "Initial deposit"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.accountId").value(accountId))
				.andExpect(jsonPath("$.type").value("DEPOSIT"))
				.andExpect(jsonPath("$.status").value("CONFIRMED"))
				.andExpect(jsonPath("$.amount").value(100.50))
				.andExpect(jsonPath("$.balanceAfter").value(100.50))
				.andExpect(jsonPath("$.description").value("Initial deposit"));

		// 3. Consultar conta e saldo atualizado (GET /accounts/{id})
		mockMvc.perform(get("/accounts/{id}", accountId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(accountId))
				.andExpect(jsonPath("$.balance").value(100.50));

		// 4. Consultar extrato (GET /accounts/{id}/statement)
		mockMvc.perform(get("/accounts/{id}/statement", accountId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].amount").value(100.50))
				.andExpect(jsonPath("$[0].balanceAfter").value(100.50))
				.andExpect(jsonPath("$[0].description").value("Initial deposit"));
	}

	@Test
	void shouldReturn404WhenAccountDoesNotExist() throws Exception {
		UUID nonexistentId = UUID.randomUUID();

		mockMvc.perform(get("/accounts/{id}", nonexistentId))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Not Found"));
	}

	@Test
	void shouldReturn400WithFieldErrorsWhenRequestIsInvalid() throws Exception {
		// Nome em branco dispara @Valid no CreateAccountRequest -> GlobalExceptionHandler devolve 400 + fieldErrors
		mockMvc.perform(post("/accounts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"holderName": "   "}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.fieldErrors[0].field").value("holderName"));
	}

	@Test
	void shouldReturn409WhenDepositingIntoBlockedAccount() throws Exception {
		// 1. Cria uma conta ativa pela API
		String createResponse = mockMvc.perform(post("/accounts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"holderName": "Carlos Souza"}
								"""))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		UUID accountId = UUID.fromString(JsonPath.read(createResponse, "$.id"));

		// 2. Bloqueia a conta direto no Postgres (o endpoint admin de bloqueio só entra na Entrega 3)
		jdbcTemplate.update("UPDATE accounts SET status = 'BLOCKED' WHERE id = ?", accountId);

		// 3. Tenta depositar e confirma HTTP 409 Conflict
		mockMvc.perform(post("/accounts/{id}/deposits", accountId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"amount": 50.00, "description": "Blocked test"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.error").value("Conflict"));

		// 4. Confirma que o saldo continuou 0.00 no banco
		mockMvc.perform(get("/accounts/{id}", accountId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(0.00));
	}

	@Test
	void shouldReturnStatementOrderedFromNewestToOldest() throws Exception {
		// 1. Cria conta
		String createResponse = mockMvc.perform(post("/accounts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"holderName": "Ana Pereira"}
								"""))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		String accountId = JsonPath.read(createResponse, "$.id");

		// 2. Faz dois depósitos em sequência (pequena pausa garante created_at distinto no Postgres)
		mockMvc.perform(post("/accounts/{id}/deposits", accountId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"amount": 50.00, "description": "First deposit"}
								"""))
				.andExpect(status().isCreated());

		Thread.sleep(10);

		mockMvc.perform(post("/accounts/{id}/deposits", accountId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"amount": 25.00, "description": "Second deposit"}
								"""))
				.andExpect(status().isCreated());

		// 3. Confirma extrato ordenado do mais recente (índice 0) para o mais antigo (índice 1)
		mockMvc.perform(get("/accounts/{id}/statement", accountId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].description").value("Second deposit"))
				.andExpect(jsonPath("$[0].amount").value(25.00))
				.andExpect(jsonPath("$[0].balanceAfter").value(75.00))
				.andExpect(jsonPath("$[1].description").value("First deposit"))
				.andExpect(jsonPath("$[1].amount").value(50.00))
				.andExpect(jsonPath("$[1].balanceAfter").value(50.00));
	}

	@Test
	void shouldRollbackAccountBalanceWhenLedgerEntryPersistenceFails() {
		// 1. Abre conta real no PostgreSQL com saldo 0.00
		Account created = accountService.openAccount("Bruno Lima");
		UUID accountId = created.getId();

		// 2. Força falha na gravação do lançamento (depois de accountRepository.save já ter atualizado o saldo)
		doThrow(new RuntimeException("Simulated ledger failure"))
				.when(ledgerEntryRepository).save(any(LedgerEntry.class));

		// 3. Executa o depósito e confirma que a exceção foi lançada
		assertThatThrownBy(() -> accountService.deposit(accountId, new BigDecimal("200.00"), "Rollback test"))
				.isInstanceOf(RuntimeException.class)
				.hasMessage("Simulated ledger failure");

		// 4. Confirma no PostgreSQL real que @Transactional desfez tudo: saldo 0.00 e 0 lançamentos
		Account reloaded = accountService.getAccount(accountId);
		assertThat(reloaded.getBalance()).isEqualByComparingTo("0.00");
		assertThat(accountService.getStatement(accountId)).isEmpty();
	}
}
