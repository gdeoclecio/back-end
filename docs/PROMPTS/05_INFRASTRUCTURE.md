# 05 — Infrastructure

## Objetivo

Registrar os prompts para implementação da camada de infraestrutura: adaptadores de saída para parser de documentos (PDF, DOCX, TXT), armazenamento de arquivos, clientes LLM, geração de embeddings, repositórios concretos e webhook.

## Data de criação

30/06/2026

## Descrição

A camada de Infrastructure implementa os contratos definidos pelas portas (outbound ports) na camada de Application. Inclui:

- **parser/**: `DocumentParser` (interface), `PdfParser`, `DocxParser`, `TxtParser`, `DocumentParserFactory`
- **file/**: `FileStorageService` para salvar e recuperar arquivos (local ou S3)
- **embedding/**: `EmbeddingService` utilizando Spring AI OpenAI Embeddings
- **llm/**: `LlmClient` utilizando Spring AI OpenAI Chat
- **persistence/**: implementações concretas de repositórios com pgvector
- **webhook/**: `WebhookNotifier` para notificações assíncronas via WebClient

---

## Histórico de Prompts

| Data | Versão | Descrição |
|------|--------|-----------|
|      |        |           |

---

## Espaço reservado para prompts futuros

<!--
Adicione aqui prompts relacionados a:
- Implementação dos parsers (PDF, DOCX, TXT)
- FileStorageService (local e/ou S3)
- EmbeddingService com OpenAI
- LlmClient com suporte a prompt template
- Repositórios com pgvector (similarity search)
- WebhookNotifier
- Configuração de filas (@Async, RabbitMQ, etc.)
-->
