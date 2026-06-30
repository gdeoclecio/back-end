# 04 — Controllers

## Objetivo

Documentar os prompts usados para criar e ajustar a camada de controllers REST: endpoints, tratamento de erros, validação de parâmetros, documentação OpenAPI e respostas padronizadas.

## Data de criação

30/06/2026

## Descrição

Os controllers expõem a API REST no contexto `/api/v1`. Incluem `DocumentController` (upload, listagem, deleção de documentos e consulta de chunks), `SessionController` (CRUD de sessões), `MessageController` (envio de mensagens com suporte a RAG) e o futuro `HealthController`. O tratamento de erros global é feito via `@RestControllerAdvice` com `ErrorResponse`.

---

## Histórico de Prompts

| Data | Versão | Descrição |
|------|--------|-----------|
|      |        |           |

---

## Espaço reservado para prompts futuros

<!--
Adicione aqui prompts relacionados a:
- Criação do HealthController
- Novos endpoints (webhook, busca, admin)
- Paginação em endpoints de listagem
- Versionamento de API
- Rate limiting
- Ajustes no tratamento de exceções
-->
