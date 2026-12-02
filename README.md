# Fintech Banking API

Projeto de uma aplicação bancária desenvolvido de forma incremental para praticar Java Backend.

## Objetivo

Construir uma API bancária começando pela modelagem em Java puro e evoluindo para Spring Boot, banco de dados, testes e outras tecnologias do ecossistema backend.

## Funcionalidades planejadas

- Cadastro de clientes
- Criação de contas
- Depósitos
- Saques
- Transferências
- Histórico de transações

## Tecnologias

- Java

## Status

Simulador em desenvolvimento em Java puro. A API REST está prevista para uma fase futura.

O domínio usa uma única classe de conta. Ela oferece depósitos, saques e transferências
entre instâncias, com valores em BRL representados por `BigDecimal` na escala de duas
casas decimais. Empréstimos, juros automáticos e tarifas ficam fora do MVP.

Os enums definem os estados das contas e os tipos e resultados das movimentações.
O cadastro e as transições de estado serão implementados na próxima etapa. O histórico
financeiro será acrescentado em uma etapa posterior.
