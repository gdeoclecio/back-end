# 08 — Webhook

## Objetivo

Documentar os prompts relacionados ao sistema de webhook: notificações assíncronas para URLs configuradas quando um documento é processado, atualizado ou quando ocorre uma falha.

## Data de criação

30/06/2026

## Descrição

O sistema de webhook notifica serviços externos sobre eventos do pipeline de documentos. Utiliza Spring WebFlux (WebClient) para chamadas HTTP não bloqueantes. Os eventos previstos incluem:

- `document.parsed`: documento processado com sucesso
- `document.embedded`: embeddings gerados e armazenados
- `document.failed`: falha em alguma etapa do pipeline
- `document.deleted`: documento removido

A configuração de URLs de webhook é feita via application.yml ou banco de dados, com suporte a retry com backoff exponencial.

---

## Histórico de Prompts

| Data | Versão | Descrição |
|------|--------|-----------|
|      |        |           |

---

## Espaço reservado para prompts futuros

<!--
Adicione aqui prompts relacionados a:
- Modelagem dos eventos e payloads
- Implementação do WebhookNotifier
- Retry com backoff exponencial
- Fila de eventos (RabbitMQ, SQS, etc.)
- Segurança (HMAC, assinatura)
- Dashboard de eventos entregues/falhos
-->
