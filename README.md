# Banco J

Banco digital fictício para estudar Java, Spring e microsserviços, com contas, depósitos simulados, transferências internas, extrato, autenticação e notificações.

O nome Banco J é provisório. Todas as operações utilizam dinheiro fictício; não há integração com instituições financeiras nem com o Pix real.

## Estado atual

**Entrega 1 concluída (`banking-service`):** serviço bancário em Java 17 + Spring Boot 4.2.0 + PostgreSQL 17 + Flyway funcionando localmente na porta `8091`, com abertura de contas (saldo inicial `0.00` em `BRL`), depósitos simulados atômicos com lançamentos imutáveis (`ledger_entries`), consulta de saldo e extrato, tratamento padronizado de erros, testes unitários e de integração (Testcontainers), seed opcional de demonstração, coleção Postman e CI no GitHub Actions.

## Como executar localmente (Entrega 1)

### Pré-requisitos
- **Java 17** (JDK 17)
- **Docker** (Docker Desktop ou Docker Engine + Docker Compose)

### 1. Subir o banco de dados (PostgreSQL 17)
Na raiz do repositório:
```powershell
docker compose up -d
```
*(Opcional: copie `.env.example` para `.env` se quiser sobrescrever porta ou credenciais locais. Nunca versione o `.env`.)*

### 2. Iniciar o `banking-service`
Na pasta `services/banking-service`:

```powershell
# Subida padrão (banco limpo, sem dados fictícios)
.\mvnw.cmd spring-boot:run
```

Para carregar os **dados fictícios de demonstração** (Alice Demo com R$ 650,00 e Bruno Demo com R$ 250,00 — opcional e idempotente):
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--banking.demo.seed.enabled=true"
```
*(Em Linux/macOS, use `./mvnw` no lugar de `.\mvnw.cmd`.)*

O serviço sobe em `http://localhost:8091` e o Flyway aplica automaticamente as migrations.

### 3. Endpoints disponíveis (Entrega 1)

| Método | Rota | Descrição | Status de sucesso |
| --- | --- | --- | --- |
| `POST` | `/accounts` | Abre uma conta `ACTIVE` com saldo `0.00` (`BRL`) | `201 Created` |
| `POST` | `/accounts/{id}/deposits` | Realiza depósito simulado e grava lançamento confirmado na mesma transação | `201 Created` |
| `GET` | `/accounts/{id}` | Consulta dados e saldo atual da conta | `200 OK` |
| `GET` | `/accounts/{id}/statement` | Consulta extrato imutável ordenado do mais recente para o mais antigo | `200 OK` |

### 4. Testar no Postman
Importe o arquivo [postman/banco-j.postman_collection.json](postman/banco-j.postman_collection.json) no Postman e execute a pasta **1. Fluxo Principal** na ordem (`1.1` a `1.4`). O `POST /accounts` salva o `accountId` automaticamente na coleção.

### 5. Executar os testes automatizados
Na pasta `services/banking-service`:
```powershell
# Suíte completa (unitários + integração com Testcontainers — requer Docker aberto)
.\mvnw.cmd test

# Apenas testes unitários (sem Docker)
.\mvnw.cmd test -Dtest=AccountServiceTest,DemoDataSeederTest
```

## Documentação

| Documento | Conteúdo |
| --- | --- |
| [Visão do projeto](docs/VISAO.md) | Objetivo, público, escopo e limites |
| [Requisitos](docs/REQUISITOS.md) | Funcionalidades, regras e critérios de aceite |
| [Arquitetura](docs/ARQUITETURA.md) | Serviços, dados, comunicação e tecnologias sugeridas |
| [Plano de implementação](docs/ROADMAP.md) | Entregas incrementais e evidências de conclusão |
| [Trilha de estudos](docs/ESTUDOS.md) | Preparação em Java e Spring ligada ao projeto |
| [Guia de testes](docs/TESTES.md) | Conceitos de testes (unitários, integração, Testcontainers) e cenários cobertos |
| [Decisões pendentes](docs/DECISOES.md) | Pontos a definir antes ou durante a implementação |

## Como ler e atualizar

Comece pela visão, consulte os requisitos e a arquitetura e use o roadmap para acompanhar as entregas. A trilha de estudos acompanha o desenvolvimento, com ritmo ajustável.

Esta é uma consolidação dos PDFs, não uma transcrição literal. As funcionalidades e a arquitetura descritas são planejadas. Sugestões de ferramentas não significam escolhas definitivas. Critérios de aceite detalham como verificar a proposta e ainda precisam ser comprovados pela implementação.

Ao implementar uma entrega, registre o resultado, atualize seu estado no roadmap e acrescente instruções de execução e teste verificadas aqui. Mantenha as decisões em aberto explícitas.

## Documentos de origem

- [Proposta](Proposta.pdf): visão do produto, arquitetura sugerida e seis etapas de implementação.
- [Roadmap Spring para o Banco J](Roadmap%20Spring%20para%20o%20Banco%20J.pdf): etapas de estudo de Java e Spring e sugestão de preparação em duas semanas.

As referências a “duas semanas” nos PDFs representam uma sugestão de ritmo, sem data de início ou prazo assumidos nesta documentação.
