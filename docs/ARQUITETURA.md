# Arquitetura planejada

Esta é a arquitetura sugerida pelos PDFs, ainda sem implementação. A evolução começa pelo serviço bancário e acrescenta os demais componentes conforme o [roadmap](ROADMAP.md).

## Responsabilidades

| Componente | Responsabilidade | Dados sob sua responsabilidade |
| --- | --- | --- |
| Identidade e clientes | Cadastro, autenticação e dados básicos dos usuários | Usuários e informações de acesso |
| Bancário | Contas, saldos, depósitos, transferências e extrato | Contas e registros financeiros |
| Notificações | Consumir eventos e registrar ou enviar avisos | Avisos gerados |
| API Gateway | Receber e encaminhar requisições aos serviços | Sem responsabilidade financeira definida |
| Broker de mensagens | Encaminhar eventos entre produtores e consumidores | Mensagens conforme configuração de entrega |

Gateway e broker são componentes de infraestrutura. Cada serviço mantém a responsabilidade por seus dados. A proposta permite uma instalação local de PostgreSQL com bancos separados por serviço.

## Fluxos principais

### Consulta de saldo

1. Cliente envia uma requisição ao gateway.
2. Gateway encaminha ao serviço bancário.
3. Serviço verifica a permissão sobre a conta e consulta seus dados.
4. Resposta retorna ao cliente pelo gateway.

### Transferência e notificação

1. Serviço bancário recebe a solicitação e verifica autorização, contas, valor e saldo.
2. Débito, crédito e registro da operação são persistidos na mesma transação.
3. A operação confirmada origina o evento `TransferenciaConcluida`.
4. Broker entrega o evento ao serviço de notificações.
5. Notificações registra os avisos para os destinatários.

Contas e transferências permanecem no mesmo serviço e banco de dados para permitir atomicidade local. A transferência concluída não depende da disponibilidade imediata do consumidor de notificações.

## Publicação confiável de eventos

O padrão Transactional Outbox foi confirmado para a entrega de eventos, ainda sem implementação: gravar a operação e o evento pendente na mesma transação e publicar o evento posteriormente. Isso trata a janela de falha entre confirmar a operação e publicar sua mensagem.

O publicador pode reenviar um evento após uma falha de confirmação. O consumidor precisa reconhecer duplicatas. Confirmações, durabilidade, novas tentativas e tratamento de mensagens com falha serão definidos na entrega de mensageria; não se assume processamento único automático pelo broker.

O exemplo de evento no PDF contém tipo, identificador da transferência, contas e valor. Ele é ilustrativo. Identificador do evento, versão do contrato, data, correlação e regras de deduplicação ainda precisam ser especificados.

## Tecnologias sugeridas nas fontes

| Área | Tecnologias e finalidade |
| --- | --- |
| Linguagem e aplicação | Java, Spring Boot e Maven |
| HTTP | Spring Web para APIs REST |
| Persistência | PostgreSQL, Spring Data JPA e Flyway |
| Segurança | Spring Security; tokens e JWT como assuntos de estudo |
| Eventos | RabbitMQ e Spring AMQP |
| Entrada | Spring Cloud Gateway |
| Ambiente local | Docker e Docker Compose |
| Testes | JUnit, Mockito quando necessário e Testcontainers |
| Documentação da API | OpenAPI e Swagger UI |
| Saúde e acompanhamento | Spring Boot Actuator e logs; Prometheus e Grafana opcionais posteriormente |
| Versionamento e experimentação | Git, GitHub e Postman ou Insomnia |

Versões e compatibilidade serão verificadas quando o ambiente for definido. Não há escolha de versões, portas, nomes de bancos ou configuração de deploy nesta documentação.

## Segurança e falhas

Cada serviço responsável pela operação verifica autorização; o gateway não substitui essa verificação. Senhas recebem hash apropriado e dados sensíveis ficam fora dos logs. CORS e CSRF serão avaliados conforme a forma de acesso e autenticação escolhida.

Chamadas HTTP precisam de tratamento de indisponibilidade e timeout. Repetições de comandos financeiros exigem idempotência. A estratégia de bloqueio para concorrência e o contrato de idempotência permanecem pendentes.

Fontes: `Proposta.pdf`, seções 2 a 7; `Roadmap Spring para o Banco J.pdf`, etapas 6 e 8 a 11.

## Garantias confirmadas para implementação

Saldo inicial zero; alterações de saldo e lançamentos correspondentes são atômicos. Transferências vinculam débito e crédito. O histórico confirmado é preservado e a conferência detecta divergências sem ajuste automático.

Estornos geram novas movimentações vinculadas, com saldos, lançamentos, vínculo e auditoria na mesma transação. Bloqueio e desbloqueio também exigem auditoria atômica. As políticas e restrições estão em [DECISOES.md](DECISOES.md); sua implementação está distribuída no [ROADMAP.md](ROADMAP.md).
