# Guia de Testes — Banco J (`banking-service`)

Este documento explica os conceitos de testes usados no projeto, como executá-los e quais cenários estão cobertos.

## 1. Tipos de testes automatizados

**Teste automatizado** é qualquer teste executado por código (via Maven), sem precisar testar manualmente no Postman a cada alteração. No projeto usamos dois níveis complementares:

| Nível | O que testa | Usa Spring / PostgreSQL? | Velocidade | Exemplo |
| --- | --- | --- | --- | --- |
| **Unitário** | Uma única classe isolada (ex.: `AccountService`) | Não (usa *mocks* no lugar dos repositórios) | Milissegundos | `AccountServiceTest` |
| **Integração** | Fluxo completo (HTTP → Controller → Service → JPA → PostgreSQL) | Sim (Spring Boot + PostgreSQL real via Testcontainers) | Alguns segundos | `BankingServiceApplicationTests` e testes da Entrega 1 |

## 2. Como executar os testes

Dentro da pasta `services/banking-service`:

```powershell
# Rodar apenas os testes unitários do AccountService (não precisa de Docker)
.\mvnw.cmd test -Dtest=AccountServiceTest

# Rodar toda a suíte de testes (incluindo integração com Testcontainers — requer Docker)
.\mvnw.cmd test
```

## 3. Conceitos e anotações usados (JUnit 5 + Mockito + AssertJ)

- **Mock (dublê):** objeto falso que substitui uma dependência real (como `AccountRepository`) para testar o serviço sem banco de dados. Ele permite configurar respostas falsas (`when`) e conferir depois se foi chamado (`verify`). *(Equivalente ao `MagicMock` em Python.)*
- **`@ExtendWith(MockitoExtension.class)`:** ativa o Mockito no JUnit 5 sem subir o contexto do Spring.
- **`@Mock`:** cria um dublê de um repositório ou dependência.
- **`@InjectMocks`:** instancia a classe testada (`AccountService`) injetando os `@Mock` no construtor.
- **`when(...).thenReturn(...)`:** define o que o mock devolve quando um método é chamado (ex.: `Optional.empty()` para simular conta não encontrada, `false` para indicar que um número de conta está livre).
- **`when(...).thenAnswer(invocation -> invocation.getArgument(0))`:** usado no `save(...)` para devolver o próprio objeto passado como 1º argumento, imitando o comportamento do Spring Data JPA.
- **`anyString()` / `any(Classe.class)`:** coringas do Mockito para aceitar qualquer valor daquele tipo.
- **`assertThat(...)` (AssertJ):** verifica se o resultado retornado bate com o esperado. Para `BigDecimal`, usamos `isEqualByComparingTo(...)` para comparar valor numérico e `.scale()` para validar as 2 casas decimais.
- **`assertThatThrownBy(() -> ...)`:** verifica se o código lançou a exceção esperada *(equivalente ao `pytest.raises` em Python)*.
- **`verify(...)` / `never()` / `verifyNoInteractions(...)`:** confirma se o serviço chamou (ou evitou chamar) os repositórios conforme a regra de negócio.
- **`ReflectionTestUtils.setField(...)`:** utilitário de teste do Spring usado para preencher campos `private` sem setter público (como `id` ou `status = BLOCKED`), preservando o encapsulamento da entidade `Account`.
- **`@ParameterizedTest` + `@ValueSource`:** executa o mesmo método de teste várias vezes com entradas diferentes *(equivalente ao `@pytest.mark.parametrize` em Python)*.
- **`@SpringBootTest` + `@Import(TestcontainersConfiguration.class)`:** sobe o contexto completo do Spring Boot conectado a um container PostgreSQL 17 real e descartável no Docker (aplicando as migrations do Flyway automaticamente).
- **`@AutoConfigureMockMvc` + `@Autowired MockMvc`:** cliente HTTP em memória que percorre `AccountController` → `AccountService` → JPA/Hibernate → PostgreSQL sem abrir porta TCP *(equivalente ao `TestClient` do FastAPI)*.
- **`JdbcTemplate`:** helper do Spring para executar SQL direto no banco de testes (ex.: marcar uma conta como `BLOCKED` enquanto o endpoint administrativo ainda não existe).
- **`@MockitoSpyBean`:** envolve um bean real do Spring (ex.: `LedgerEntryRepository`) permitindo que funcione normalmente contra o banco, mas possibilitando simular uma falha pontual para provar o rollback de `@Transactional`.

## 4. Cenários cobertos

### `AccountServiceTest` (testes unitários — 12 execuções)

| Método de teste | Cenário testado | Resultado esperado |
| --- | --- | --- |
| `openAccountCreatesActiveAccountWithZeroBalanceAndTrimmedHolderName` | Abertura de conta com espaços nas pontas (`"  Maria Silva  "`) | Faz `trim`, gera número de 8 dígitos, moeda `BRL`, saldo `0.00` (escala 2), status `ACTIVE` e salva no repositório |
| `openAccountRejectsBlankHolderName` | Abertura de conta com nome em branco (`"   "`) | Lança `IllegalArgumentException` e não interage com nenhum repositório |
| `getAccountThrowsWhenAccountDoesNotExist` | Consulta de conta por ID inexistente | Lança `AccountNotFoundException` |
| `getStatementReturnsEntriesWhenAccountExists` | Consulta de extrato de conta existente | Retorna os lançamentos devolvidos pelo `LedgerEntryRepository` |
| `getStatementThrowsWhenAccountDoesNotExist` | Consulta de extrato de conta inexistente | Lança `AccountNotFoundException` sem consultar o `LedgerEntryRepository` |
| `depositCreditsAccountAndCreatesConfirmedLedgerEntry` | Depósito válido (`150.50`) com descrição em branco | Credita o saldo (`150.50`), cria `LedgerEntry` (`DEPOSIT` / `CONFIRMED`, `balanceAfter = 150.50`, descrição padrão `"Simulated deposit"`) e salva conta e lançamento |
| `depositThrowsWhenAccountDoesNotExist` | Depósito em conta inexistente | Lança `AccountNotFoundException` e não salva conta nem lançamento |
| `depositThrowsWhenAccountIsBlocked` | Depósito em conta com status `BLOCKED` | Lança `AccountBlockedException`, mantém saldo `0.00` e não salva nada |
| `depositThrowsWhenAmountIsInvalid` *(4 casos)* | Depósito com valores `0`, `0.00`, `-10.00` e `10.123` | Lança `InvalidMonetaryAmountException`, mantém saldo `0.00` e não salva nada |

### `AccountIntegrationTest` (testes de integração com Testcontainers — 6 testes)

| Método de teste | Cenário testado | Resultado esperado |
| --- | --- | --- |
| `shouldOpenAccountDepositAndQueryBalanceAndStatement` | Fluxo completo via HTTP (`POST /accounts` → `POST /deposits` → `GET /accounts/{id}` → `GET /statement`) | Status `201`/`200`, saldo `0.00` → `100.50` e 1 lançamento confirmado persistido no PostgreSQL |
| `shouldReturn404WhenAccountDoesNotExist` | `GET /accounts/{id}` com UUID inexistente | HTTP `404 Not Found` via `GlobalExceptionHandler` |
| `shouldReturn400WithFieldErrorsWhenRequestIsInvalid` | `POST /accounts` com `holderName` em branco | HTTP `400 Bad Request` com `fieldErrors[0].field = "holderName"` |
| `shouldReturn409WhenDepositingIntoBlockedAccount` | Depósito em conta marcada como `BLOCKED` no PostgreSQL | HTTP `409 Conflict` e saldo permanece `0.00` |
| `shouldReturnStatementOrderedFromNewestToOldest` | Dois depósitos consecutivos (`50.00` e `25.00`) | Extrato devolve o mais recente primeiro (`25.00`, `balanceAfter: 75.00`) e o mais antigo depois (`50.00`) |
| `shouldRollbackAccountBalanceWhenLedgerEntryPersistenceFails` | Falha forçada ao salvar `LedgerEntry` após atualizar o saldo da conta | `@Transactional` faz rollback no PostgreSQL: saldo continua `0.00` e extrato permanece vazio |
