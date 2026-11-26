# Trilha de estudos

Trilha baseada no roadmap de Spring fornecido. É uma sequência de aprendizado, distinta das entregas de implementação. Exercícios podem ser pequenos e não precisam virar código definitivo do Banco J.

| Etapa | Assuntos | Evidência prática para avançar |
| --- | --- | --- |
| 0. Java | Classes, objetos, construtores, encapsulamento, composição, interfaces, polimorfismo, exceções, coleções, enum, Optional, lambdas e BigDecimal | Criar um exercício de conta, depósito e transferência sem Spring |
| 1. Spring Framework | Framework, bean, IoC, injeção de dependências, componentes e injeção por construtor | Explicar o que é um bean e como as dependências são conectadas |
| 2. Spring Boot | Initializr, starters, Maven, pom.xml, classe principal, configuração, variáveis de ambiente e perfis | Criar, executar e explicar uma aplicação simples e seus arquivos |
| 3. Spring Web | HTTP, REST, JSON, métodos, códigos de resposta, controllers, parâmetros, ResponseEntity e camadas | Criar API em memória para criar, listar e consultar contas |
| 4. Validação e erros | DTOs, validação de campos, exceções, ControllerAdvice e ExceptionHandler | Recusar depósito negativo com resposta clara e consistente |
| 5. Persistência | PostgreSQL, JPA, Hibernate, Spring Data JPA, entidades, relacionamentos, consultas, paginação e Flyway | Persistir e consultar contas, mantendo dados após reiniciar |
| 6. Transações e concorrência | ACID, Transactional, rollback, isolamento, bloqueio otimista e pessimista, idempotência e extrato | Testar falha parcial, saldo insuficiente e transferências simultâneas |
| 7. Testes | JUnit, Mockito, testes Spring, API, integração e Testcontainers | Verificar regras e integrações com cenários de sucesso, erro e repetição |
| 8. Segurança | Autenticação, autorização, filtros, hash de senhas, perfis, tokens, JWT, CORS e CSRF | Impedir acesso a conta alheia mesmo alterando o identificador da URL |
| 9. Comunicação | HTTP entre serviços, timeout, indisponibilidade, RabbitMQ, Spring AMQP, roteamento, confirmações, novas tentativas, duplicatas e outbox | Consumir evento de transferência e criar aviso com tratamento de repetição |
| 10. Microsserviços | Limites de responsabilidade, monólito modular, dados por serviço, falhas parciais, Spring Cloud, gateway, configuração e resiliência | Explicar a separação entre identidade, bancário e notificações e integrar o gateway |
| 11. Entrega | Logs, correlação, Actuator, métricas, rastreamento, OpenAPI, Docker, Compose e README | Executar, documentar e investigar o sistema; avaliar painéis posteriormente |

Não é necessário dominar uma etapa perfeitamente antes de avançar. Os testes começam na primeira API e crescem junto com o projeto.

## Preparação sugerida em duas semanas

| Período relativo | Foco | Meta |
| --- | --- | --- |
| Dias 1 a 2 | Java e BigDecimal | Classes simples de conta e transferência |
| Dias 3 a 4 | Spring, beans e dependências | Explicar a conexão entre componentes |
| Dias 5 a 6 | Boot, Maven e configuração | Criar e executar uma aplicação |
| Dias 7 a 9 | Web, REST e JSON | Pequena API de contas |
| Dias 10 a 12 | JPA, PostgreSQL e repositórios | Persistir e consultar contas |
| Dias 13 a 14 | Validação, erros e testes iniciais | Validar depósito e testar regras básicas |

Esse calendário é uma sugestão da fonte, sem início definido e sem prazo obrigatório. Ajustar o ritmo à base de Java; segurança, mensageria e temas avançados podem acompanhar a implementação.

## Ponto de partida

Verificar compreensão de classes e objetos, interfaces, construtores e dependências e exceções. Usar os exercícios para identificar o que precisa de revisão.

Fonte: `Roadmap Spring para o Banco J.pdf`, etapas 0 a 11 e seção sobre preparação em duas semanas.
