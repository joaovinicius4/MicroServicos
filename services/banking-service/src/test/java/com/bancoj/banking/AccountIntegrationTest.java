package com.bancoj.banking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

// Sobe o Spring Boot completo conectado a um PostgreSQL 17 real no Docker (Testcontainers)
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class AccountIntegrationTest {

	// Cliente HTTP em memória para chamar nossos endpoints sem subir servidor externo
	@Autowired
	private MockMvc mockMvc;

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
}
