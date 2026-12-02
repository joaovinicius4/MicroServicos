# Decisões e pendências

Este registro distingue orientações presentes nos PDFs, decisões de escopo confirmadas e escolhas ainda pendentes. As decisões abaixo ainda não foram implementadas; não há versões verificadas.

## Orientações da proposta

| Orientação | Motivo apresentado | Estado |
| --- | --- | --- |
| Banco fictício, com dinheiro simulado | Aprender regras e cuidados sem operar dinheiro real | Premissa do projeto |
| Java e Spring | Base de aprendizado do projeto | Direção da proposta |
| Manter contas e transferências no serviço bancário | Permitir débito e crédito na mesma transação local | Arquitetura proposta |
| Separar identidade, bancário e notificações | Delimitar responsabilidades | Arquitetura proposta |
| Cada serviço controla seus dados | Manter responsabilidade por consulta e alteração | Arquitetura proposta |
| Notificar após a operação financeira | Evitar dependência da disponibilidade imediata de notificações | Comportamento esperado |
| Construir incrementalmente | Obter entregas pequenas, executáveis e testáveis | Plano proposto |

## Decisões confirmadas em 26/11/2026

Contexto: fortalecer a consistência financeira, a rastreabilidade e a execução do Banco J sem exigir todas as funcionalidades na primeira entrega. Decisões confirmadas pelo usuário durante a revisão do planejamento.

| Tema | Decisão | Consequência |
| --- | --- | --- |
| Histórico e saldo | Saldo inicial zero; cada alteração tem lançamento correspondente, gravado na mesma transação; débito e crédito de transferência ficam vinculados | Conferência compara saldo armazenado com a soma dos lançamentos |
| Modelo inicial | Movimentações vinculadas com conferência de saldo | Partidas dobradas completas ficam como evolução, sem exigência para o núcleo |
| Preservação | Não editar nem apagar movimentações confirmadas | Correções financeiras usam novas movimentações vinculadas |
| Divergências | Detectar e registrar, sem correção automática | Investigar a causa antes de qualquer ajuste |
| Estorno | Somente transferências; total e uma única vez; administrador com motivo e auditoria | Depósitos e estorno parcial ficam fora do escopo inicial |
| Condições do estorno | Recusar com conta bloqueada ou saldo insuficiente na conta originalmente creditada | Nenhuma conta fica negativa; desbloqueio exige ação administrativa auditada |
| Bloqueio | Permitir consultas; impedir depósito, envio, recebimento e estorno | Aplicar a regra a todas as operações afetadas |
| Auditoria administrativa | Bloqueio e desbloqueio registram autor, conta, ação, data e motivo obrigatórios na mesma transação | Falha de auditoria impede confirmar a alteração |
| Idempotência | Mesma chave e mesmos dados retornam o resultado original; dados diferentes são recusados; simultaneidade não duplica a operação | Escopo, armazenamento e validade ainda precisam ser definidos |
| Eventos | Operação e evento pendente são atômicos; publicação posterior por outbox | Broker indisponível não impede confirmar depósito ou transferência; recuperação trata duplicatas |
| Execução e qualidade | Docker Compose, dados fictícios opcionais, coleção Postman e integração contínua desde os primeiros fluxos | Testes obrigatórios de regras e integração precisam passar para concluir uma entrega |
| Sequência | Histórico e testes acompanham o núcleo; auditoria acompanha administração; estorno vem depois do núcleo validado | Roadmap atualizado para sete entregas |

Alternativas consideradas: partidas dobradas completas no início; correção automática de divergências; edição do histórico; estornos parciais e de depósitos; saldo negativo no estorno; concluir toda a qualidade apenas ao final. O escopo confirmado preserva o histórico e prioriza entregas incrementais.

## Decisões confirmadas em 01/12/2026

Contexto: início da Entrega 1 (Base bancária e execução reproduzível) com geração do primeiro serviço (`banking-service`) via Spring Initializr.

| Tema | Decisão | Consequência |
| --- | --- | --- |
| Idioma do código | Código-fonte, pacotes, tabelas e contratos de API em inglês; documentação e registro de estudo em português | Alinhamento com convenções comuns de ecossistema Spring e portfólio técnico |
| Ambiente e versões | Java 17, Spring Boot 4.2.0, Maven Wrapper 3.9.9 e PostgreSQL `17-alpine` (Docker Compose e Testcontainers) | Ambiente padronizado e reproduzível sem exigir Maven global; Maven 3.9.9 escolhido por compatibilidade com IntelliJ |
| Organização inicial | Serviços sob `services/<nome-do-servico>`, iniciando por `services/banking-service` com pacote base `com.bancoj.banking` | Isola cada microsserviço mantendo `docs/` e `docker-compose.yml` na raiz |
| Evolução de schema | Flyway gerencia o schema (`spring.flyway.enabled=true`) e Hibernate apenas valida (`ddl-auto=validate`), com `open-in-view=false` | Evita alterações implícitas de tabela em runtime e garante histórico versionado de banco |
| Configuração local | Variáveis de ambiente com valores padrão apenas para desenvolvimento local, documentadas em `.env.example` (sem versionar `.env`) | Facilita execução local sem segredos versionados |
| Portas locais | Faixa dedicada ao Banco J: `8090` (futuro API Gateway), `8091` (`banking-service`), `8092` (futuro identidade) e `8093` (futuro notificações) | Evita conflito com portas `8080`/`8081` usadas por outros projetos locais |
| Dinheiro (moeda e precisão) | Moeda única `BRL`; valores monetários em `BigDecimal` com escala fixa de 2 casas decimais no Java e `NUMERIC(19, 2)` no PostgreSQL; entradas com mais de 2 casas decimais são recusadas | Evita imprecisão de ponto flutuante e garante consistência entre aplicação e banco |
| Modelo inicial de conta (`accounts`) | Identificador `UUID`, `account_number` único, `holder_name`, `currency` (`BRL`), `balance` inicial `0.00` (`>= 0`), `status` (`ACTIVE`/`BLOCKED`), `version` para controle otimista e timestamps `TIMESTAMPTZ` | Permite abrir e consultar contas na Entrega 1 sem depender do serviço de identidade; `owner_user_id` será adicionado via migration na Entrega 3 |
| Modelo inicial de lançamentos (`ledger_entries`) | Identificador `UUID`, referência obrigatória a `accounts`, `type` (`DEPOSIT`), `status` (`CONFIRMED`), `amount` (`> 0`), `balance_after` (`>= 0`), `description` e `created_at` (`TIMESTAMPTZ`); registros imutáveis (`@Immutable` e repositório append-only sem `delete`) | Preserva histórico financeiro auditável desde o primeiro fluxo (RN-11) e prepara a conferência de saldo da Entrega 2 |

## Pendências antes de cada implementação

| Tema | O que definir | Quando resolver |
| --- | --- | --- |
| Identidade do projeto | Confirmar nome Banco J e descrição pública | Antes da apresentação pública |
| Ambiente | Versões compatíveis de Java, Boot, Maven e, depois, Spring Cloud | Ao iniciar os componentes correspondentes |
| Organização do código | Estrutura de serviços, pacotes, identificadores e convenções | Ao criar o primeiro serviço |
| Conta | Dados obrigatórios, identificador, vínculo com cliente e quantidade de contas por cliente | Antes de modelar contas |
| Dinheiro | Moeda, escala, precisão, arredondamento e limites de valor | Antes de implementar operações |
| Depósitos | Quem pode adicionar dinheiro fictício e como impedir uso indevido do recurso | Antes de implementar depósitos e segurança |
| Situação da conta | Estados adicionais e resultado de bloqueio concorrente com movimentação; efeitos do bloqueio já definidos acima | Antes de validar situação e administrar contas |
| Transferência | Política para origem igual ao destino e representação de operações recusadas | Antes de implementar transferências |
| Idempotência | Formato, escopo, armazenamento e validade da chave; comportamento de repetição já definido acima | Antes de concluir transferências confiáveis |
| Concorrência | Estratégia de bloqueio, ordem de acesso e tratamento de conflitos | Antes de concluir transferências confiáveis |
| Extrato | Ordenação, paginação, filtros e campos retornados | Ao definir o contrato de consulta |
| Autenticação | Estratégia de tokens, emissão, validação, expiração e permissões administrativas | Antes de implementar identidade e segurança |
| APIs | Rotas, DTOs, códigos HTTP e formato de erro | Antes de implementar cada fluxo |
| Eventos | Contratos, versões, identificação, correlação e deduplicação | Antes da mensageria |
| Entrega de mensagens | Detalhes da outbox, confirmações, durabilidade, novas tentativas e mensagens com falha | Na etapa de eventos e notificações |
| Notificações | Registro interno ou envio externo, canais e consulta dos avisos | Antes de implementar notificações |
| Infraestrutura | Portas, bancos, configuração, segredos e execução local | Ao preparar cada dependência |
| Interface e métricas | Necessidade de interface web, Prometheus e Grafana | Após funcionamento do núcleo |

## Como registrar uma decisão resolvida

Para cada escolha, registrar data, contexto, alternativas relevantes, decisão e consequências. Atualizar os documentos afetados e incluir evidências de validação quando existirem. Uma sugestão só deve ser descrita como implementada após verificação no repositório.

Fontes: `Proposta.pdf` e `Roadmap Spring para o Banco J.pdf`. A lista de pendências foi revisada após as decisões confirmadas; os detalhes nela mantidos ainda precisam ser resolvidos.
