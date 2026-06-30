# 09 — Tests

## Objetivo

Registrar os prompts utilizados na criação e manutenção dos testes automatizados: unitários (JUnit 5 + Mockito), de integração (Testcontainers + PostgreSQL) e de contrato/API.

## Data de criação

30/06/2026

## Descrição

A estratégia de testes abrange três níveis:

- **Testes unitários**: serviços, mappers, validadores — com Mockito para isolar dependências
- **Testes de integração**: repositórios JPA, pipeline RAG completo, LLM client mockado — com Testcontainers (PostgreSQL + pgvector)
- **Testes de API**: controllers via `@WebMvcTest` ou `@SpringBootTest` com `TestRestTemplate`

O banco de dados de testes utiliza Testcontainers com a imagem `pgvector/pgvector:pg17` para garantir o ambiente realista.

---

## Histórico de Prompts

| Data | Versão | Descrição |
|------|--------|-----------|
|      |        |           |

---

## Espaço reservado para prompts futuros

<!--
Adicione aqui prompts relacionados a:
- Testes unitários de serviços e mappers
- Testes de integração com Testcontainers
- Testes de controllers (WebMvcTest)
- Testes do pipeline RAG completo
- Cobertura de código
- Testes de contrato (API)
- Testes de carga com k6 ou Gatling
-->
