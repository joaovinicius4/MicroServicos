# Plano de implementação

A Entrega 1 está concluída; as entregas 2 a 7 estão pendentes. Este plano atualiza a proposta original com as decisões confirmadas em 26/11/2026. Não há datas de execução ou prazos definidos.

## 1. Base bancária e execução reproduzível

- [x] Definir versões compatíveis, estrutura inicial, moeda, precisão e escala monetária.
- [x] Criar o serviço bancário com Spring Boot, PostgreSQL e migrations.
- [x] Criar contas com saldo inicial zero e depósitos simulados.
- [x] Registrar cada alteração de saldo com seu lançamento correspondente na mesma transação.
- [x] Consultar saldo e extrato; preservar lançamentos confirmados contra edição e exclusão.
- [x] Preparar Docker Compose para as dependências já utilizadas, sem exigir os componentes futuros.
- [x] Fornecer dados fictícios de demonstração carregados explicitamente e de forma opcional.
- [x] Criar coleção Postman para o fluxo disponível, configuração sem segredos e instruções verificadas.
- [x] Configurar integração contínua com os primeiros testes de regras e persistência.

Conclusão: criar conta, depositar e consultar saldo e extrato funciona; dados sobrevivem ao reinício; saldo e lançamento são atômicos. Outra pessoa executa o fluxo documentado. Os testes obrigatórios passam na integração contínua.

## 2. Transferências confiáveis e conferência financeira

Depende da base bancária. Esta entrega valida o núcleo financeiro antes de acrescentar estornos.

- [ ] Transferir entre duas contas com validação de saldo e situação.
- [ ] Vincular débito e crédito à mesma transferência e gravá-los com os saldos atomicamente.
- [ ] Implementar idempotência: mesma chave e mesmos dados retornam o resultado original; dados diferentes com a mesma chave são recusados.
- [ ] Definir escopo, armazenamento e validade da chave, inclusive comportamento de solicitações simultâneas.
- [ ] Implementar controle de concorrência para evitar gasto duplicado do saldo.
- [ ] Conferir o saldo armazenado pela soma dos lançamentos a partir de zero; detectar e registrar divergências, sem correção automática.
- [ ] Testar sucesso, saldo insuficiente, valor inválido, destino inexistente e rollback após falha parcial.
- [ ] Testar duas transferências simultâneas de R$ 80,00 com saldo de R$ 100,00: no máximo uma confirma.
- [ ] Simular confirmação seguida de perda da resposta HTTP e reenvio: deve haver uma única transferência.
- [ ] Testar mesma chave com dados diferentes e solicitações simultâneas com a mesma chave.
- [ ] Ampliar coleção Postman, dados de demonstração e testes na integração contínua.

Conclusão: transferências preservam o total entre as contas, não duplicam débitos e não deixam alterações parciais. A conferência identifica uma divergência induzida em teste sem modificar o saldo.

## 3. Usuários, segurança e auditoria administrativa

- [ ] Criar o serviço de identidade, cadastro, login e armazenamento seguro de senhas.
- [ ] Implementar permissões de cliente e administrador e vínculo com a titularidade.
- [ ] Testar consulta e movimentação de conta alheia, inclusive acesso direto ao serviço responsável.
- [ ] Implementar consulta administrativa, bloqueio e desbloqueio.
- [ ] Exigir motivo e registrar autor, conta, ação e data junto da alteração de situação, na mesma transação.
- [ ] Permitir consultas em conta bloqueada, mas impedir depósitos, envio e recebimento de transferências.
- [ ] Testar rollback da alteração de situação quando a auditoria falha e ausência de permissão administrativa.
- [ ] Definir e testar o resultado de bloqueio concorrente com uma movimentação.
- [ ] Atualizar coleção Postman, demonstração e integração contínua com os fluxos protegidos.

Conclusão: usuários acessam somente recursos autorizados; bloqueios respeitam a política e nenhuma alteração administrativa é confirmada sem auditoria.

## 4. Eventos e notificações recuperáveis

- [ ] Subir RabbitMQ e definir contratos e identificação dos eventos.
- [ ] Registrar operação financeira e evento pendente na mesma transação, usando Transactional Outbox.
- [ ] Publicar eventos de depósito e transferência concluídos e criar o serviço de notificações.
- [ ] Persistir avisos e impedir duplicação do mesmo aviso ao destinatário em reentregas.
- [ ] Tratar confirmações, novas tentativas e mensagens com falha.
- [ ] Testar RabbitMQ indisponível durante a operação: depósito e transferência confirmam com evento pendente.
- [ ] Testar queda após commit e antes da publicação, retomada e reentrega após falha de confirmação.
- [ ] Comprovar que a recuperação publica os eventos pendentes sem duplicar notificações.
- [ ] Ampliar Docker Compose e testes de integração com mensageria.

Conclusão: indisponibilidade do broker ou de notificações não invalida operações financeiras confirmadas; após recuperação, os avisos são processados sem duplicação.

## 5. Estorno rastreável

Depende das entregas 2 e 3; nesta sequência, integra também a infraestrutura de eventos da entrega 4. Não bloqueia a primeira demonstração do núcleo financeiro.

- [ ] Permitir somente ao administrador estornar transferências, com motivo e auditoria obrigatórios.
- [ ] Permitir apenas estorno total e uma única vez por transferência.
- [ ] Gerar nova movimentação vinculada à original, preservando todos os lançamentos anteriores.
- [ ] Recusar estorno se alguma conta estiver bloqueada ou se faltar saldo na conta originalmente creditada; não permitir saldo negativo.
- [ ] Gravar saldos, lançamentos de compensação, vínculo e auditoria atomicamente.
- [ ] Testar autorização, repetição e solicitações simultâneas de estorno, saldo insuficiente, conta bloqueada e rollback.
- [ ] Definir o contrato de resposta e a representação do estorno no extrato; definir sua relação com eventos e avisos antes da implementação.
- [ ] Atualizar demonstração, coleção Postman e testes obrigatórios.

Conclusão: uma transferência pode ser integralmente compensada uma única vez, com histórico preservado e rastreável; recusas não alteram saldos. Estorno de depósitos e estorno parcial ficam fora desta entrega.

## 6. Gateway e integração da execução

- [ ] Adicionar o API Gateway e configurar rotas para os fluxos existentes.
- [ ] Integrar os componentes no Docker Compose já iniciado na entrega 1.
- [ ] Documentar endpoints, configuração, inicialização e dados opcionais de demonstração.
- [ ] Validar a coleção Postman no fluxo integrado, incluindo autenticação, movimentação e administração.
- [ ] Verificar que o acesso pelo gateway preserva as regras de autorização e idempotência.

Conclusão: outra pessoa inicia o sistema integrado e experimenta os fluxos documentados, sem segredos versionados e com os testes obrigatórios aprovados.

## 7. Observabilidade e apresentação

- [ ] Consolidar logs sem dados sensíveis e identificadores de requisição, operação e evento.
- [ ] Disponibilizar indicadores de saúde e documentar como investigar falhas e divergências.
- [ ] Revisar evidências dos testes financeiros, de segurança, recuperação e estorno.
- [ ] Atualizar README, arquitetura, requisitos, decisões e exemplos conforme o estado implementado.
- [ ] Avaliar métricas e painéis opcionais.
- [ ] Avaliar interface web opcional.

Conclusão: os fluxos principais têm evidências de teste, execução documentada e recursos para investigar falhas. Painéis e interface web não bloqueiam a conclusão do backend.

## Critérios comuns a todas as entregas

Marcar itens somente após implementação e verificação. Cada entrega mantém documentação, coleção Postman e testes coerentes com os fluxos disponíveis. Falha em testes obrigatórios de regras e integração impede considerar a entrega concluída. A coleção Postman complementa esses testes com um roteiro demonstrável.

As entregas anteriores à segurança são incrementos locais de desenvolvimento; a demonstração com perfis e permissões depende da entrega 3. Os testes de falha entram junto do comportamento correspondente, sem esperar pela etapa final.

Referências: `Proposta.pdf`, seção 8, e decisões confirmadas pelo usuário em 26/11/2026, registradas em [DECISOES.md](DECISOES.md). O plano passou de seis para sete etapas para dar ao estorno uma entrega própria e antecipar execução reproduzível e integração contínua.
