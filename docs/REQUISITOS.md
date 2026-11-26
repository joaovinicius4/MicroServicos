# Requisitos

Estado: planejado. Os critérios abaixo são verificações propostas a partir dos documentos de origem; nenhum deles foi validado em código.

## Requisitos funcionais

| ID | Requisito | Critério de aceite |
| --- | --- | --- |
| RF-01 | Cadastrar e autenticar usuários | Usuário consegue cadastrar-se, entrar e consultar seus próprios dados; credenciais inválidas são recusadas |
| RF-02 | Abrir e consultar conta | Uma conta criada pode ser consultada com saldo e situação |
| RF-03 | Realizar depósito simulado | Valor válido aumenta o saldo e aparece no extrato; zero ou valor negativo é recusado |
| RF-04 | Transferir entre contas internas | Débito, crédito e registro da operação são confirmados juntos |
| RF-05 | Consultar extrato | Depósitos e transferências apresentam data, valor e situação, respeitando o acesso do titular |
| RF-06 | Gerar notificações | Depósito e transferência concluídos originam os avisos correspondentes; transferência gera aviso para remetente e destinatário |
| RF-07 | Administrar contas | Administrador autorizado consulta, bloqueia e desbloqueia contas; cliente não realiza essas ações administrativas |

## Regras de negócio e confiabilidade

| ID | Regra | Verificação esperada |
| --- | --- | --- |
| RN-01 | Operações usam exclusivamente dinheiro fictício | Nenhuma operação depende de liquidação ou integração financeira real |
| RN-02 | Valor de depósito ou transferência deve ser maior que zero | Valores zero e negativos são recusados sem alteração de saldo |
| RN-03 | Transferência exige saldo suficiente | Tentativa acima do saldo é recusada e os saldos permanecem iguais |
| RN-04 | Contas envolvidas precisam existir e ter situação válida para a operação | Destino inexistente é recusado; conta bloqueada permite consultas, mas impede depósito, envio, recebimento e estorno |
| RN-05 | Débito, crédito e registro financeiro formam uma unidade transacional | Falha durante a gravação desfaz as alterações; não há débito ou crédito isolado |
| RN-06 | Repetir a mesma solicitação não pode duplicar a transferência | Reenvio identificado como a mesma operação não gera novo débito |
| RN-07 | Operações concorrentes não podem gastar o mesmo saldo indevidamente | Com saldo de R$ 100,00, duas transferências simultâneas de R$ 80,00 não são ambas aprovadas |
| RN-08 | A notificação é posterior à operação financeira | Indisponibilidade de notificações não desfaz uma transferência concluída |
| RN-09 | Cliente acessa somente dados e contas autorizados | Trocar o identificador na URL não permite consultar ou movimentar conta alheia |
| RN-10 | Mensagens repetidas precisam ser tratadas | Reentrega de evento não duplica o mesmo aviso ao destinatário |

## Exemplo de referência

João possui R$ 500,00 e Maria R$ 200,00. Uma transferência de R$ 100,00 deixa os saldos em R$ 400,00 e R$ 300,00. O extrato registra a movimentação e os avisos são produzidos posteriormente. A soma dos saldos permanece R$ 700,00.

## Requisitos de qualidade

| Área | Expectativa planejada |
| --- | --- |
| Precisão | Usar representação decimal apropriada para dinheiro; estudar `BigDecimal` e definir escala e arredondamento |
| Segurança | Armazenar senhas com hash apropriado, exigir autenticação e verificar permissões no serviço responsável |
| Privacidade | Não expor senhas, tokens ou informações sensíveis em logs |
| Persistência | Preservar contas e movimentações após reiniciar a aplicação; versionar mudanças de estrutura |
| Erros | Validar entradas e retornar respostas consistentes, sem detalhes internos indevidos |
| Mensageria | Tratar falhas de publicação, reentregas e confirmação de processamento |
| Observabilidade | Disponibilizar logs, identificadores de requisição ou operação e informações de saúde |
| Reprodutibilidade | Documentar dependências, configuração, inicialização e testes à medida que forem implementados |

## Estratégia de validação

- Testes unitários para regras e validações.
- Testes de integração para persistência, rollback, concorrência e mensageria.
- Testes de API para entradas, respostas e autorização por conta e perfil.
- Testes de recuperação para reenvio de solicitação, evento duplicado e indisponibilidade temporária de notificações.
- Roteiro manual pelas APIs, com Postman ou ferramenta equivalente, para demonstrar o fluxo completo.

Endpoints, códigos HTTP, payloads e contratos de eventos serão definidos antes das respectivas implementações. Não há contrato de API aprovado neste momento.

Fontes: `Proposta.pdf`, seções 1, 4, 5 e 7; `Roadmap Spring para o Banco J.pdf`, etapas 4, 6, 7, 8 e 9.

## Ampliação de escopo confirmada em 26/11/2026

As decisões completas estão em [DECISOES.md](DECISOES.md), com sequência e critérios no [ROADMAP.md](ROADMAP.md). Os itens abaixo complementam os requisitos iniciais e ainda aguardam implementação.

| ID | Requisito | Critério de aceite |
| --- | --- | --- |
| RF-08 | Conferir saldo e histórico | A partir de saldo inicial zero, comparar saldo armazenado com a soma dos lançamentos; detectar e registrar divergências sem corrigir automaticamente |
| RF-09 | Estornar transferência | Administrador com motivo e auditoria gera uma nova movimentação total vinculada à original, uma única vez; conta bloqueada ou saldo insuficiente na conta originalmente creditada impede o estorno |
| RF-10 | Auditar administração | Bloqueio e desbloqueio registram autor, conta, ação, data e motivo na mesma transação da alteração; falha desfaz a alteração |
| RN-11 | Preservar o histórico confirmado | Não editar nem excluir movimentações confirmadas; cada alteração de saldo tem lançamento correspondente na mesma transação |
| RN-12 | Distinguir repetição de conflito | Mesma chave e mesmos dados retornam o resultado original; mesma chave com dados diferentes é recusada; concorrência com mesma chave produz uma única operação |
| RN-13 | Recuperar publicação de eventos | Operação e evento pendente são gravados atomicamente; broker indisponível não impede confirmar a operação; recuperação não duplica avisos |

Estorno parcial e de depósitos ficam fora do escopo inicial. Não permitir saldo negativo para viabilizar estorno. A coleção Postman, os dados fictícios opcionais, Docker Compose e testes obrigatórios em integração contínua acompanham as entregas correspondentes.
