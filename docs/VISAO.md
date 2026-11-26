# Visão do projeto

## Objetivo

Construir um backend de banco digital fictício que permita aprender a desenvolver APIs, persistir dados e integrar serviços, com atenção à consistência das movimentações, segurança e tratamento de falhas.

O núcleo do projeto é realizar transferências corretamente. A arquitetura evolui em etapas para incluir identidade, notificações, gateway, testes e observabilidade.

## Usuários previstos

| Perfil | Responsabilidade |
| --- | --- |
| Cliente | Cadastrar-se, autenticar-se, consultar seus dados e contas e realizar operações permitidas |
| Administrador | Consultar e administrar contas, incluindo bloqueio e desbloqueio, conforme permissões específicas |

## Escopo planejado

- Cadastro, login e consulta de dados do próprio usuário.
- Abertura de conta e consulta de saldo e situação.
- Depósitos com dinheiro simulado.
- Transferências entre contas do próprio sistema.
- Extrato de depósitos e transferências com data, valor e situação.
- Avisos de depósito e de transferência enviada ou recebida.
- Consulta administrativa, bloqueio e desbloqueio de contas.

A primeira entrega é uma API bancária pequena. O conjunto acima representa a visão de chegada, distribuída no [roadmap](ROADMAP.md).

## Expansões opcionais

Chaves Pix fictícias para transferências internas, limites de transferência, tipos de conta, relatórios e interface web. Essas funcionalidades não são condições para concluir o núcleo inicial.

## Limites

O projeto é educacional e não é adequado para movimentar dinheiro real. Integrações bancárias reais e Pix real estão fora do escopo. A primeira versão pode ser utilizada inteiramente pelas APIs.

## Resultados de aprendizado

Desenvolver APIs REST; delimitar responsabilidades entre serviços; modelar e persistir dados; proteger operações; trabalhar com transações, concorrência e idempotência; integrar serviços por eventos; executar componentes localmente; testar e investigar falhas.

## Critério de sucesso do projeto

Demonstrar o fluxo de cadastro e acesso, conta, depósito, transferência, extrato e notificação; comprovar as regras financeiras e de acesso com testes; e fornecer instruções para outra pessoa executar e experimentar o sistema.

Fonte: `Proposta.pdf`, seções 1, 7, 8 e 9.
