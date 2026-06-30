# Documento de Arquitetura — API RAG Assistant

## 1. Arquitetura Geral

O sistema segue **Clean Architecture** com 5 camadas concêntricas, onde dependências apontam sempre para dentro (regra da dependência inversa). Nenhuma camada interna conhece a externa.

```
┌─────────────────────────────────────────────────────────────┐
│                    CONFIGURATION                            │
│  Beans · CORS · Security · OpenAPI · Property Sources       │
├─────────────────────────────────────────────────────────────┤
│                      CONTROLLERS                            │
│  HTTP Adapter · Validação de entrada · DTOs de request      │
├─────────────────────────────────────────────────────────────┤
│                    APPLICATION                               │
│  Use Cases · Orquestração · Transações · Portas de entrada  │
├─────────────────────────────────────────────────────────────┤
│                      DOMAIN                                  │
│  Entidades · Value Objects · Domain Services · Repositories │
│  Events · Specifications · Regras de negócio puras          │
├─────────────────────────────────────────────────────────────┤
│                   INFRASTRUCTURE                             │
│  Persistence (pgvector) · LLM Client · Embedding Client     │
│  n8n Webhook Client · File Storage · Adaptadores            │
└─────────────────────────────────────────────────────────────┘
```

### Responsabilidade de cada camada

| Camada | Responsabilidade |
|---|---|
| **Domain** | Núcleo do negócio. Entidades puras sem anotações de framework. Regras de chunking, validação de documentos, entidades ricas. Interfaces de repositório (portas de saída). |
| **Application** | Casos de uso. Orquestra o fluxo entre Domain e Infrastructure. Define portas de entrada (inbound ports) e DTOs de uso específico. Gerencia transações. Não contém regras de negócio. |
| **Controllers** | Adaptadores HTTP. Traduz requisições REST para chamadas de Application. Valida dados de entrada (Bean Validation). Converte Application DTOs para Response DTOs. |
| **Infrastructure** | Implementações concretas das portas de saída do domínio. Adaptadores para PostgreSQL (pgvector), LLM, Embedding, n8n, File System. Sabe de Spring, JPA, RestTemplate/WebClient. |
| **Configuration** | Beans, propriedades, CORS, OpenAPI/Swagger, Security, Scheduling. Fios da aplicação. |

---

## 2. Organização das Pastas

```
src/main/java/com/ragassistant/
├── controller/
│   ├── document/
│   │   └── DocumentController.java
│   ├── message/
│   │   └── MessageController.java
│   ├── session/
│   │   └── SessionController.java
│   └── health/
│       └── HealthController.java
│
├── application/
│   ├── port/
│   │   ├── inbound/
│   │   │   ├── DocumentUseCase.java
│   │   │   ├── MessageUseCase.java
│   │   │   └── SessionUseCase.java
│   │   └── outbound/
│   │       ├── DocumentRepository.java
│   │       ├── MessageRepository.java
│   │       ├── SessionRepository.java
│   │       ├── EmbeddingRepository.java
│   │       ├── LLMClient.java
│   │       ├── EmbeddingClient.java
│   │       └── WebhookClient.java
│   ├── service/
│   │   ├── DocumentApplicationService.java
│   │   ├── MessageApplicationService.java
│   │   ├── SessionApplicationService.java
│   │   └── HealthService.java
│   └── dto/
│       ├── request/
│       │   ├── UploadDocumentRequest.java
│       │   ├── SendMessageRequest.java
│       │   └── CreateSessionRequest.java
│       └── response/
│           ├── DocumentResponse.java
│           ├── DocumentStatusResponse.java
│           ├── MessageResponse.java
│           ├── SessionResponse.java
│           ├── SourceResponse.java
│           └── ErrorResponse.java
│
├── domain/
│   ├── entity/
│   │   ├── Document.java
│   │   ├── DocumentChunk.java
│   │   ├── Conversation.java
│   │   ├── Message.java
│   │   └── Source.java
│   ├── vo/
│   │   ├── Email.java
│   │   ├── DocumentStatus.java  (enum)
│   │   ├── MessageRole.java     (enum)
│   │   └── ChunkMetadata.java
│   ├── service/
│   │   ├── DocumentDomainService.java
│   │   ├── ChunkingDomainService.java
│   │   └── RelevanceDomainService.java
│   ├── event/
│   │   ├── DocumentUploadedEvent.java
│   │   ├── DocumentProcessedEvent.java
│   │   └── MessageCreatedEvent.java
│   └── repository/
│       ├── DocumentRepository.java        (interface)
│       ├── DocumentChunkRepository.java
│       ├── ConversationRepository.java
│       └── MessageRepository.java
│
├── infrastructure/
│   ├── persistence/
│   │   ├── entity/
│   │   │   ├── DocumentJpaEntity.java
│   │   │   ├── DocumentChunkJpaEntity.java
│   │   │   ├── ConversationJpaEntity.java
│   │   │   └── MessageJpaEntity.java
│   │   ├── repository/
│   │   │   ├── JpaDocumentRepository.java
│   │   │   ├── JpaDocumentChunkRepository.java
│   │   │   ├── JpaConversationRepository.java
│   │   │   └── JpaMessageRepository.java
│   │   ├── mapper/
│   │   │   ├── DocumentMapper.java
│   │   │   └── MessageMapper.java
│   │   └── adapter/
│   │       ├── DocumentRepositoryAdapter.java
│   │       ├── DocumentChunkRepositoryAdapter.java
│   │       ├── ConversationRepositoryAdapter.java
│   │       └── MessageRepositoryAdapter.java
│   ├── llm/
│   │   ├── LLMClientImpl.java
│   │   └── config/
│   │       └── LLMProperties.java
│   ├── embedding/
│   │   ├── EmbeddingClientImpl.java
│   │   └── config/
│   │       └── EmbeddingProperties.java
│   ├── webhook/
│   │   ├── WebhookClientImpl.java
│   │   └── config/
│   │       └── WebhookProperties.java
│   ├── file/
│   │   ├── FileStorageService.java
│   │   └── config/
│   │       └── FileStorageProperties.java
│   └── parser/
│       ├── PdfParser.java
│       ├── DocxParser.java
│       └── TxtParser.java
│
├── config/
│   ├── OpenApiConfig.java
│   ├── CorsConfig.java
│   ├── SchedulingConfig.java
│   └── AppConfig.java
│
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── DocumentNotFoundException.java
│   ├── DocumentProcessingException.java
│   ├── LLMException.java
│   ├── EmbeddingException.java
│   └── InvalidFileFormatException.java
│
└── util/
    ├── UuidGenerator.java
    └── DocumentParserFactory.java
```

### Justificativa de cada diretório

| Diretório | Por que existe |
|---|---|
| `controller/` | Adaptador de entrada REST. Isola o framework web do resto da aplicação. |
| `application/service/` | Casos de uso. Orquestra o fluxo sem conter regras de negócio. |
| `application/port/inbound/` | Contratos que os controllers chamam. Define a API da aplicação. |
| `application/port/outbound/` | Portas de saída que o domínio exige e a infraestrutura implementa. |
| `application/dto/` | Objetos de transferência entre camadas. Evita expor entidades. |
| `domain/entity/` | Entidades ricas com regras de negócio, sem dependência de framework. |
| `domain/vo/` | Value Objects imutáveis com comportamento próprio. |
| `domain/service/` | Serviços de domínio para operações que não cabem em uma única entidade. |
| `domain/event/` | Eventos de domínio para desacoplamento entre agregados. |
| `domain/repository/` | Interfaces que o domínio define (portas de saída). A infra implementa. |
| `infrastructure/persistence/entity/` | Entidades JPA anotadas com @Entity. Separadas das entidades de domínio. |
| `infrastructure/persistence/repository/` | Interfaces Spring Data JPA. |
| `infrastructure/persistence/mapper/` | Conversão entre JPA Entity e Domain Entity. |
| `infrastructure/persistence/adapter/` | Implementa as interfaces do domínio, delegando ao JPA. |
| `infrastructure/llm/` | Implementação concreta do cliente LLM (OpenAI, Anthropic, etc.). |
| `infrastructure/embedding/` | Cliente do serviço de embeddings (OpenAI, SentenceTransformers, etc.). |
| `infrastructure/webhook/` | Cliente HTTP para disparar webhooks para o n8n. |
| `infrastructure/file/` | Armazenamento de arquivos (local ou S3). |
| `infrastructure/parser/` | Parsers específicos para cada formato de documento. |
| `config/` | Beans Spring, CORS, OpenAPI, propriedades de configuração. |
| `exception/` | Tratamento global de exceções e exceções customizadas. |
| `util/` | Utilitários genéricos sem regra de negócio. |

---

## 3. Fluxos Principais

### 3.1 Upload de Documento

```
[CLIENTE]                    [API]                          [INFRA]
    │                          │                               │
    │  POST /documents/upload  │                               │
    │──────────────────────────►│                               │
    │                          │  1. Valida arquivo            │
    │                          │     (tamanho, extensão)       │
    │                          │                               │
    │                          │  2. Cria Document entity      │
    │                          │     status = PENDING          │
    │                          │                               │
    │                          │  3. Salva arquivo no storage  │
    │                          ├──────────────────────────────►│
    │                          │                               │
    │                          │  4. Persiste Document no DB   │
    │                          ├──────────────────────────────►│
    │                          │                               │
    │                          │  5. Dispara processamento     │
    │                          │     assíncrono (Event)        │
    │                          │                               │
    │  { id, status: PENDING } │                               │
    │◄──────────────────────────│                               │
    │                          │                               │
    │                          │  === PROCESSAMENTO ASYNC ===  │
    │                          │                               │
    │                          │  6. Atualiza status: PARSING  │
    │                          │                               │
    │                          │  7. Parse do documento        │
    │                          │     (PDF/ DOCX / TXT)         │
    │                          │                               │
    │                          │  8. Chunking do texto         │
    │                          │     (tokens, overlap,        │
    │                          │      estratégia semântica)    │
    │                          │                               │
    │                          │  9. Gera embeddings           │
    │                          │     para cada chunk           │
    │                          ├──────────────────────────────►│
    │                          │                               │
    │                          │ 10. Persiste chunks +         │
    │                          │     embeddings no pgvector     │
    │                          ├──────────────────────────────►│
    │                          │                               │
    │                          │ 11. Atualiza status: DONE     │
    │                          │                               │
    │                          │ 12. Dispara webhook n8n       │
    │                          ├──────────────────────────────►│
    │                          │                               │
```

### 3.2 Pergunta do Usuário

```
[FRONTEND]                   [API]                          [INFRA]
    │                          │                               │
    │  POST /sessions/{id}/    │                               │
    │  messages                │                               │
    │──────────────────────────►│                               │
    │                          │  1. Valida input               │
    │                          │                               │
    │                          │  2. Salva Message (role:USER) │
    │                          ├──────────────────────────────►│
    │                          │                               │
    │                          │  3. Gera embedding da         │
    │                          │     pergunta                  │
    │                          ├──────────────────────────────►│
    │                          │                               │
    │                          │  4. Busca vetorial por        │
    │                          │     similaridade (pgvector)    │
    │                          │     cosine / inner_product    │
    │                          │     LIMIT top_k               │
    │                          ├──────────────────────────────►│
    │                          │                               │
    │                          │  5. Ranking e filtragem       │
    │                          │     (relevance score > limiar)│
    │                          │                               │
    │                          │  6. Montagem do contexto      │
    │                          │     (prompt template)         │
    │                          │                               │
    │                          │  7. Envia para LLM            │
    │                          ├──────────────────────────────►│
    │                          │                               │
    │                          │  8. Recebe resposta           │
    │                          ◄───────────────────────────────│
    │                          │                               │
    │                          │  9. Salva Message (role:ASSISTANT)
    │                          ├──────────────────────────────►│
    │                          │                               │
    │                          │ 10. Monta response com        │
    │                          │     sources                   │
    │                          │                               │
    │  { message, sources }    │                               │
    │◄──────────────────────────│                               │
```

---

## 4. Serviços da Aplicação

### 4.1 Domain Services

| Serviço | Responsabilidade | Entradas | Saídas | Dependências |
|---|---|---|---|---|
| **DocumentDomainService** | Regras de validação de documento (tamanho, formato, conteúdo mínimo). Geração de ID. | Raw bytes, filename, content type | Document entity validado | Nenhuma (puro) |
| **ChunkingDomainService** | Estratégia de chunking: divisão do texto em chunks com overlap. Define metadados de cada chunk. | String texto, config (chunk_size, overlap) | List<DocumentChunk> | Nenhuma (puro) |
| **RelevanceDomainService** | Calcula e filtra scores de relevância. Aplica threshold mínimo. | List<Source> com scores, threshold | List<Source> filtrada e ordenada | Nenhuma (puro) |

### 4.2 Application Services

| Serviço | Responsabilidade | Entradas | Saídas | Dependências |
|---|---|---|---|---|
| **DocumentApplicationService** | Orquestra upload, parse, chunking, embedding, persistência. Dispara eventos de domínio. | UploadDocumentRequest (MultipartFile) | DocumentResponse (id, status, filename, createdAt) | DocumentDomainService, ChunkingService, EmbeddingService, DocumentRepository, FileStorageService, DocumentParserFactory, EventPublisher |
| **MessageApplicationService** | Orquestra pergunta → embedding → busca vetorial → ranking → montagem contexto → LLM → resposta. | SendMessageRequest (sessionId, content) | MessageResponse (message, sources) | EmbeddingService, VectorSearchRepository, RelevanceDomainService, LLMClient, MessageRepository, ConversationRepository |
| **SessionApplicationService** | CRUD de sessões (conversas). | CreateSessionRequest (title, metadata) | SessionResponse (id, title, createdAt) | ConversationRepository |
| **HealthService** | Verifica saúde do sistema: DB, LLM, Embedding, Storage. | Nenhuma | HealthResponse (status, componentes) | DataSource, LLMClient, EmbeddingClient, FileStorageService |

### 4.3 Infrastructure Services

| Serviço | Responsabilidade | Entradas | Saídas | Dependências |
|---|---|---|---|---|
| **EmbeddingService** | Gera vetor de embedding para texto. | String texto | float[] vector (dimensão fixa) | EmbeddingClient (OpenAI / local) |
| **VectorSearchRepository** | Busca por similaridade cossenoidal no pgvector. | float[] queryVector, int topK, UUID sessionId | List<Source> com scores | JdbcTemplate / JPA native query |
| **LLMClientImpl** | Envia prompt + contexto para LLM e retorna resposta. | String systemPrompt, String userMessage, List<Source> | String resposta | RestTemplate / WebClient |
| **WebhookClientImpl** | Dispara webhook para n8n com payload do evento. | DocumentUploadedEvent payload | void | RestTemplate |
| **FileStorageService** | Salva / recupera arquivos do disco ou S3. | MultipartFile / filename | Path / InputStream | FileStorageProperties |
| **DocumentParserFactory** | Factory que retorna o parser correto baseado no content type. | Bytes, filename | String texto extraído | PdfParser, DocxParser, TxtParser |

---

## 5. Entidades do Domínio

### 5.1 Document

- **Propósito**: Representa um documento enviado pelo usuário para ser processado.
- **Atributos conceituais**:
  - `id`: UUID — identificador único
  - `filename`: String — nome original do arquivo
  - `contentType`: String — MIME type
  - `size`: Long — tamanho em bytes
  - `status`: DocumentStatus (PENDING, PARSING, CHUNKING, EMBEDDING, DONE, FAILED)
  - `errorMessage`: String? — motivo da falha se houver
  - `createdAt`: Instant
  - `updatedAt`: Instant
- **Comportamentos**:
  - `validate()` — lança exceção se filename vazio ou extensão não suportada
  - `markAsProcessing(step)` — transiciona status
  - `markAsDone()` — status final de sucesso
  - `markAsFailed(error)` — status final de erro

### 5.2 DocumentChunk

- **Propósito**: Fragmento do documento processado e vetorizado.
- **Atributos conceituais**:
  - `id`: UUID
  - `documentId`: UUID — referência ao documento de origem
  - `content`: String — texto do fragmento
  - `chunkIndex`: Integer — ordem sequencial
  - `tokenCount`: Integer — quantidade de tokens
  - `metadata`: ChunkMetadata (pageNumber?, section?, headers?)
  - `createdAt`: Instant
- **Comportamentos**:
  - `calculateTokenCount()` — computa tokens internamente

### 5.3 Conversation

- **Propósito**: Sessão de conversa do usuário. Mantém contexto da interação.
- **Atributos conceituais**:
  - `id`: UUID
  - `title`: String
  - `metadata`: JSON? — informações adicionais
  - `createdAt`: Instant
  - `updatedAt`: Instant
- **Comportamentos**:
  - `addMessage(Message)` — adiciona mensagem à conversa
  - `getContextWindow()` — retorna últimas N mensagens para contexto

### 5.4 Message

- **Propósito**: Uma troca individual na conversa (pergunta ou resposta).
- **Atributos conceituais**:
  - `id`: UUID
  - `conversationId`: UUID
  - `role`: MessageRole (USER, ASSISTANT)
  - `content`: String
  - `sources`: List<Source>? — apenas para respostas do assistente
  - `createdAt`: Instant
- **Comportamentos**:
  - `addSource(Source)` — vincula fonte consultada

### 5.5 Source

- **Propósito**: Referência a um chunk utilizado como fonte para gerar a resposta.
- **Atributos conceituais**:
  - `chunkId`: UUID
  - `documentId`: UUID
  - `documentName`: String
  - `content`: String — trecho utilizado
  - `relevanceScore`: Double — similaridade cossenoidal
  - `pageNumber`: Integer? — página de origem

### 5.6 Embedding (conceitual)

- **Propósito**: Vetor numérico que representa o chunk semanticamente.
- **Não é uma entidade separada no domínio**. É tratado como atributo do chunk na camada de infraestrutura.
- **Dimensão**: 1536 (OpenAI Ada-002) ou 768 (modelo local).
- **Indexado via pgvector** com índice IVFFlat ou HNSW.

---

## 6. Banco de Dados

### 6.1 Modelagem Conceitual

```
┌─────────────────────┐
│      documents       │
├─────────────────────┤
│ id            UUID  │ PK
│ filename      TEXT  │ NOT NULL
│ content_type  TEXT  │ NOT NULL
│ size          BIGINT│ NOT NULL
│ status        TEXT  │ NOT NULL  (PENDING|PARSING|CHUNKING|EMBEDDING|DONE|FAILED)
│ error_message TEXT  │ NULL
│ created_at    TIMEST│ NOT NULL
│ updated_at    TIMEST│ NOT NULL
│ metadata      JSONB │ NULL
└────────┬────────────┘
         │ 1
         │
         │ N
┌────────┴──────────────────┐
│     document_chunks        │
├────────────────────────────┤
│ id                 UUID    │ PK
│ document_id        UUID    │ FK → documents.id
│ content            TEXT    │ NOT NULL
│ chunk_index        INTEGER │ NOT NULL
│ token_count        INTEGER │ NOT NULL
│ metadata           JSONB   │ NULL
│ embedding          VECTOR  │ NOT NULL (dimensão 1536)
│ created_at         TIMEST  │ NOT NULL
└────────────────────────────┘

┌─────────────────────┐
│    conversations     │
├─────────────────────┤
│ id            UUID  │ PK
│ title         TEXT  │ NOT NULL
│ metadata      JSONB │ NULL
│ created_at    TIMEST│ NOT NULL
│ updated_at    TIMEST│ NOT NULL
└────────┬────────────┘
         │ 1
         │
         │ N
┌──────────────────────────┐
│        messages           │
├──────────────────────────┤
│ id               UUID    │ PK
│ conversation_id  UUID    │ FK → conversations.id
│ role             TEXT    │ NOT NULL (USER|ASSISTANT)
│ content          TEXT    │ NOT NULL
│ sources          JSONB   │ NULL  (array de sources)
│ created_at       TIMEST  │ NOT NULL
└──────────────────────────┘
```

### 6.2 Índices

```sql
-- Documentos
CREATE INDEX idx_documents_status ON documents(status);
CREATE INDEX idx_documents_created_at ON documents(created_at DESC);

-- Chunks
CREATE INDEX idx_chunks_document_id ON document_chunks(document_id);
CREATE INDEX idx_chunks_created_at ON document_chunks(created_at);

-- Busca vetorial (pgvector)
CREATE INDEX idx_chunks_embedding_hnsw
  ON document_chunks
  USING hnsw (embedding vector_cosine_ops)
  WITH (m = 16, ef_construction = 200);

-- Conversas e mensagens
CREATE INDEX idx_messages_conversation_id ON messages(conversation_id);
CREATE INDEX idx_messages_created_at ON messages(created_at);
CREATE INDEX idx_conversations_created_at ON conversations(created_at DESC);
```

### 6.3 pgvector

- Extensão habilitada: `CREATE EXTENSION IF NOT EXISTS vector;`
- Dimensão do vetor: 1536 (padrão OpenAI Ada-002)
- Índice: **HNSW** (melhor performance em busca de similaridade)
- Operador de distância: **cosseno** (`vector_cosine_ops` ou `<=>`)
- Query de busca vetorial:

```sql
SELECT
  dc.id,
  dc.content,
  dc.document_id,
  d.filename AS document_name,
  dc.metadata->>'page_number' AS page_number,
  1 - (dc.embedding <=> :queryVector) AS relevance_score
FROM document_chunks dc
JOIN documents d ON d.id = dc.document_id
WHERE d.status = 'DONE'
ORDER BY dc.embedding <=> :queryVector
LIMIT :topK
```

### 6.4 Chaves e UUID

- Todas as chaves primárias são UUID v4 geradas na aplicação (não no banco).
- `UUID` mapeado como `java.util.UUID` no Java e `uuid` no PostgreSQL.
- Chaves estrangeiras com índices para joins.

---

## 7. Endpoints REST

### 7.1 Documentos

| Método | Path | Descrição | Request Body | Response |
|---|---|---|---|---|
| POST | `/api/v1/documents/upload` | Upload de documento | Multipart file | `201` → DocumentResponse |
| GET | `/api/v1/documents` | Lista documentos do usuário | Query params (status, page, size, sort) | `200` → Page<DocumentResponse> |
| GET | `/api/v1/documents/{id}` | Detalhe do documento | — | `200` → DocumentResponse |
| GET | `/api/v1/documents/{id}/status` | Status atual do processamento | — | `200` → DocumentStatusResponse |
| DELETE | `/api/v1/documents/{id}` | Remove documento e chunks | — | `204` No Content |

### 7.2 Conversas / Sessões

| Método | Path | Descrição | Request Body | Response |
|---|---|---|---|---|
| POST | `/api/v1/sessions` | Cria nova conversa | `{ "title": "..." }` | `201` → SessionResponse |
| GET | `/api/v1/sessions` | Lista conversas | Query params (page, size, sort) | `200` → Page<SessionResponse> |
| GET | `/api/v1/sessions/{id}` | Detalhe da conversa | — | `200` → SessionResponse |
| DELETE | `/api/v1/sessions/{id}` | Exclui conversa e mensagens | — | `204` No Content |

### 7.3 Mensagens

| Método | Path | Descrição | Request Body | Response |
|---|---|---|---|---|
| POST | `/api/v1/sessions/{sessionId}/messages` | Envia pergunta e recebe resposta | `{ "content": "..." }` | `201` → MessageResponse |
| GET | `/api/v1/sessions/{sessionId}/messages` | Histórico de mensagens | Query params (page, size) | `200` → Page<MessageResponse> |

### 7.4 Health

| Método | Path | Descrição | Response |
|---|---|---|---|
| GET | `/api/v1/health` | Status do sistema | `200` → HealthResponse |
| GET | `/api/v1/health/liveness` | Liveness probe (K8s) | `200` |
| GET | `/api/v1/health/readiness` | Readiness probe (K8s) | `200` / `503` |

### 7.5 OpenAPI

- Swagger UI em `/swagger-ui.html`
- OpenAPI JSON em `/api-docs`
- Documentação gerada por anotações `@Operation`, `@Schema`

---

## 8. Integração com n8n

### 8.1 Objetivo

Notificar o n8n quando um documento terminar de ser processado, permitindo automações como:

- Notificar usuário (e-mail, Slack, Discord)
- Gatilhar workflow de enriquecimento
- Atualizar planilha de controle

### 8.2 Webhook

- **Método**: POST
- **URL**: configurável em `application.yml` → `app.webhook.document-processed-url`
- **Timeout**: 5 segundos (assíncrono — não blocante)
- **Retry**: 3 tentativas com backoff exponencial (1s, 2s, 4s)

### 8.3 Payload

```json
{
  "event": "document.processed",
  "timestamp": "2026-06-29T14:30:00Z",
  "data": {
    "documentId": "uuid",
    "filename": "relatorio.pdf",
    "status": "DONE",
    "chunkCount": 42,
    "processedAt": "2026-06-29T14:30:00Z"
  }
}
```

### 8.4 Quando é disparado

- Após a conclusão bem-sucedida do fluxo: Parse → Chunking → Embedding → Persistência
- Não é disparado em caso de falha (o documento fica como FAILED)

### 8.5 Tratamento de Erro

- Se o webhook falhar, o processamento do documento **não** é revertido
- O erro é logado (warn) e ignorado — o documento permanece DONE
- Um mecanismo de retentativa tenta 3 vezes com intervalo crescente
- Se todas as tentativas falharem, o evento é descartado e um log de erro é gerado
- Futuramente: tabela `webhook_failures` para reprocessamento manual

---

## 9. Integração com o Frontend

### 9.1 Contrato de Respostas

#### DocumentResponse

```json
{
  "id": "uuid",
  "filename": "relatorio.pdf",
  "contentType": "application/pdf",
  "size": 1048576,
  "status": "DONE",
  "errorMessage": null,
  "createdAt": "2026-06-29T14:30:00Z",
  "updatedAt": "2026-06-29T14:35:00Z"
}
```

#### SessionResponse

```json
{
  "id": "uuid",
  "title": "Análise de relatório financeiro",
  "metadata": {},
  "createdAt": "2026-06-29T14:30:00Z",
  "updatedAt": "2026-06-29T14:45:00Z"
}
```

#### MessageResponse

```json
{
  "id": "uuid",
  "conversationId": "uuid",
  "role": "ASSISTANT",
  "content": "Conforme o relatório de 2025, o lucro líquido foi de R$ 2.3 milhões...",
  "sources": [
    {
      "documentId": "uuid",
      "documentName": "relatorio.pdf",
      "chunkId": "uuid",
      "content": "O lucro líquido atingiu R$ 2.3 milhões em 2025...",
      "relevanceScore": 0.92,
      "pageNumber": 15
    }
  ],
  "createdAt": "2026-06-29T14:45:00Z"
}
```

#### DocumentStatusResponse

```json
{
  "documentId": "uuid",
  "status": "EMBEDDING",
  "progress": {
    "currentStep": "embedding",
    "totalSteps": 4,
    "stepDescription": "Gerando vetores de embedding"
  },
  "updatedAt": "2026-06-29T14:32:00Z"
}
```

#### ErrorResponse

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Documento não encontrado com o ID: uuid",
  "path": "/api/v1/documents/uuid",
  "timestamp": "2026-06-29T14:30:00Z",
  "details": {
    "documentId": "uuid"
  }
}
```

#### HealthResponse

```json
{
  "status": "UP",
  "components": {
    "database": { "status": "UP", "details": { "latencyMs": 5 } },
    "llm": { "status": "UP", "details": { "model": "gpt-4o" } },
    "embedding": { "status": "UP", "details": { "model": "text-embedding-3-small" } },
    "storage": { "status": "UP", "details": { "freeSpaceMb": 50000 } }
  }
}
```

### 9.2 Padrões de Paginação

```json
{
  "content": [ ... ],
  "page": 0,
  "size": 20,
  "totalElements": 150,
  "totalPages": 8,
  "first": true,
  "last": false,
  "sort": { "sorted": true, "unsorted": false, "empty": false }
}
```

- Parâmetros de paginação: `?page=0&size=20&sort=createdAt,desc`
- Default: `page=0, size=20, sort=createdAt,desc`

---

## 10. Tratamento de Erros

### 10.1 Padronização de Respostas HTTP

| Código | Significado | Quando ocorre |
|---|---|---|
| **400** | Bad Request | Validação de entrada falhou, formato de arquivo inválido, chunk_size inválido |
| **404** | Not Found | Documento, sessão ou mensagem não encontrada |
| **409** | Conflict | Documento já está sendo processado, operação concorrente inválida |
| **409** | Conflict | Upload duplicado (mesmo hash) |
| **413** | Payload Too Large | Arquivo excede tamanho máximo permitido |
| **422** | Unprocessable Entity | Documento vazio, conteúdo não extraível |
| **500** | Internal Server Error | Falha inesperada no servidor |
| **502** | Bad Gateway | LLM ou serviço de embedding indisponível |
| **503** | Service Unavailable | Banco de dados fora, rate limit excedido |

### 10.2 Payload de Erro

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Mensagem amigável para o usuário",
  "path": "/api/v1/documents/upload",
  "timestamp": "2026-06-29T14:30:00Z",
  "details": {
    "field": "file",
    "reason": "O arquivo deve ser PDF, DOCX ou TXT"
  }
}
```

### 10.3 Hierarquia de Exceções

```
RuntimeException
├── DocumentNotFoundException      → 404
├── SessionNotFoundException       → 404
├── MessageNotFoundException       → 404
├── InvalidFileFormatException     → 400
├── FileSizeExceededException      → 413
├── DocumentProcessingException   → 422 (erro durante parse/chunk/embed)
├── ConcurrentProcessingException → 409
├── DuplicateDocumentException    → 409
├── LLMException                  → 502
├── EmbeddingException            → 502
└── HealthCheckException          → 503
```

### 10.4 GlobalExceptionHandler

- Um único `@RestControllerAdvice` captura todas as exceções
- Mapeia cada exceção customizada para o HTTP status apropriado
- Para erros de validação (`@Valid` / `@Validated`): retorna 400 com lista de field errors
- Para erros não mapeados: retorna 500 genérico (stack trace logada, não exposta)
- Formato consistente em todas as respostas

---

## 11. Dependências Maven

### 11.1 Core

| GroupId | ArtifactId | Versão | Finalidade |
|---|---|---|---|
| `org.springframework.boot` | `spring-boot-starter-web` | 3.4.x | REST API (Tomcat, Jackson) |
| `org.springframework.boot` | `spring-boot-starter-validation` | 3.4.x | Bean Validation |
| `org.springframework.boot` | `spring-boot-starter-data-jpa` | 3.4.x | JPA + Hibernate |
| `org.springframework.boot` | `spring-boot-starter-actuator` | 3.4.x | Health, metrics, probes |

### 11.2 Banco de Dados

| GroupId | ArtifactId | Versão | Finalidade |
|---|---|---|---|
| `org.postgresql` | `postgresql` | 42.7.x | Driver PostgreSQL |
| `org.springframework.boot` | `spring-boot-starter-jdbc` | 3.4.x | JdbcTemplate para queries vetoriais |
| `io.hypersistence` | `hypersistence-utils-hibernate-63` | 3.8.x | Suporte a JSONB com Hibernate 6 |
| `com.github.jasync-sql` | `jasync-postgresql` | (opcional) | Cliente reativo (futuro) |

### 11.3 Embedding / LLM / Vector

| GroupId | ArtifactId | Versão | Finalidade |
|---|---|---|---|
| `org.springframework.ai` | `spring-ai-openai-spring-boot-starter` | 1.0.x | Cliente OpenAI (Embedding + Chat) |
| `org.springframework.ai` | `spring-ai-pgvector-store-spring-boot-starter` | 1.0.x | Vector store pgvector integrado |

**Alternativa sem Spring AI:**

| GroupId | ArtifactId | Finalidade |
|---|---|---|
| `com.theokanning.openai-gpt3-java` | `service` | Cliente OpenAI alternativo |
| `com.azure` | `azure-ai-openai` | Azure OpenAI |

### 11.4 Webhook

| GroupId | ArtifactId | Finalidade |
|---|---|---|
| `org.springframework.boot` | `spring-boot-starter-webflux` | WebClient reativo para webhook |

### 11.5 Document Parsing

| GroupId | ArtifactId | Finalidade |
|---|---|---|
| `org.apache.pdfbox` | `pdfbox` | 3.0.x | Leitura de PDF |
| `org.apache.poi` | `poi-ooxml` | 5.3.x | Leitura de DOCX |

### 11.6 Utility

| GroupId | ArtifactId | Finalidade |
|---|---|---|
| `org.projectlombok` | `lombok` | Redução de boilerplate |
| `org.mapstruct` | `mapstruct` | Mapeamento de entidades |
| `com.fasterxml.jackson.core` | `jackson-databind` | Serialização JSON |
| `net.logstash.logback` | `logstash-logback-encoder` | Logs estruturados JSON |

### 11.7 Documentação

| GroupId | ArtifactId | Finalidade |
|---|---|---|
| `org.springdoc` | `springdoc-openapi-starter-webmvc-ui` | 2.7.x | OpenAPI + Swagger UI |

### 11.8 Testes

| GroupId | ArtifactId | Finalidade |
|---|---|---|
| `org.springframework.boot` | `spring-boot-starter-test` | Testes unitários e integração |
| `org.testcontainers` | `testcontainers` | 1.20.x | Containers para testes |
| `org.testcontainers` | `postgresql` | pgvector em testes |
| `org.mockito` | `mockito-core` | Mocks |
| `com.h2database` | `h2` | (opcional) Banco em memória para testes |

### 11.9 Observabilidade (futuro)

| GroupId | ArtifactId | Finalidade |
|---|---|---|
| `io.micrometer` | `micrometer-tracing-bridge-brave` | Tracing distribuído |
| `io.opentelemetry` | `opentelemetry-exporter-otlp` | OpenTelemetry |
| `org.springframework.boot` | `spring-boot-starter-aop` | AOP para métricas |

---

## 12. Roadmap

### Etapa 1 — Fundação do Projeto

**Objetivo**: Projeto Spring Boot compilando com estrutura de pacotes vazia.

- [ ] Gerar projeto Spring Boot com Spring Initializr
- [ ] Configurar `application.yml` com datasource PostgreSQL
- [ ] Adicionar dependências Maven
- [ ] Criar estrutura de diretórios completa (vazia)
- [ ] Configurar OpenAPI / Swagger
- [ ] Configurar CORS
- [ ] Configurar Logback JSON
- [ ] Criar HealthController + HealthService (ping no banco)
- [ ] Configurar liveness/readness probes do Actuator
- [ ] **Critério**: `mvn clean compile` passa, `/health` retorna UP

### Etapa 2 — Camada de Domínio

**Objetivo**: Entidades, Value Objects, enums, serviços de domínio puros.

- [ ] Implementar `DocumentStatus` enum
- [ ] Implementar `MessageRole` enum
- [ ] Implementar `Document` entity (regras de validação, transição de status)
- [ ] Implementar `DocumentChunk` entity
- [ ] Implementar `Conversation` entity
- [ ] Implementar `Message` entity
- [ ] Implementar `Source` VO
- [ ] Implementar `ChunkMetadata` VO
- [ ] Implementar `DocumentDomainService`
- [ ] Implementar `ChunkingDomainService`
- [ ] Implementar `RelevanceDomainService`
- [ ] Definir interfaces de repositório (portas de saída)
- [ ] Definir eventos de domínio
- [ ] **Critério**: Testes unitários de todas as regras de negócio passando (sem Spring)

### Etapa 3 — Persistência (PostgreSQL + pgvector)

**Objetivo**: JPA entities, repositórios, adaptadores, migrations.

- [ ] Criar migration: tabela `documents`
- [ ] Criar migration: tabela `document_chunks` com coluna `vector(1536)`
- [ ] Criar migration: tabela `conversations`
- [ ] Criar migration: tabela `messages`
- [ ] Criar migration: índices (incluindo HNSW no pgvector)
- [ ] Implementar `JpaDocumentEntity` + `JpaDocumentChunkEntity` + `JpaConversationEntity` + `JpaMessageEntity`
- [ ] Implementar repositórios Spring Data JPA
- [ ] Implementar mappers (MapStruct)
- [ ] Implementar adaptadores (implementam interfaces do domínio)
- [ ] Implementar `VectorSearchRepository` com `JdbcTemplate` (busca por similaridade)
- [ ] **Critério**: Testes de integração com Testcontainers (pgvector) inserindo e consultando dados

### Etapa 4 — Upload e Processamento de Documentos

**Objetivo**: Upload → Parse → Chunking → Embedding → Persistência

- [ ] Implementar `FileStorageService` (salvar em disco)
- [ ] Implementar `PdfParser` (Apache PDFBox)
- [ ] Implementar `DocxParser` (Apache POI)
- [ ] Implementar `TxtParser`
- [ ] Implementar `DocumentParserFactory`
- [ ] Implementar `EmbeddingClient` (Spring AI OpenAI ou REST)
- [ ] Implementar `EmbeddingService` (Application)
- [ ] Implementar `DocumentApplicationService` (orquestração)
- [ ] Implementar `DocumentController` (POST /upload, GET /documents, GET /documents/{id}, GET /documents/{id}/status)
- [ ] Implementar processamento assíncrono (`@Async` ou `@EventListener`)
- [ ] **Critério**: Upload de PDF de 10 páginas → chunking → embedding → chunks no pgvector → status DONE

### Etapa 5 — Pergunta e Resposta (RAG)

**Objetivo**: Pergunta → Embedding → Busca vetorial → LLM → Resposta com fontes

- [ ] Implementar `LLMClient` (Spring AI OpenAI)
- [ ] Implementar `MessageApplicationService` (orquestração RAG)
- [ ] Implementar `MessageController` (POST /sessions/{id}/messages)
- [ ] Implementar `SessionController` (CRUD de sessões)
- [ ] Implementar prompt template para RAG
- [ ] Implementar filtro de relevância (threshold)
- [ ] Implementar construção de resposta com sources
- [ ] **Critério**: Pergunta → resposta coerente com fontes corretas → sources no JSON

### Etapa 6 — Webhook n8n

**Objetivo**: Notificar n8n ao final do processamento

- [ ] Implementar `WebhookClient` (WebClient)
- [ ] Configurar retry com backoff exponencial
- [ ] Disparar no evento `DocumentProcessedEvent`
- [ ] Log de falhas
- [ ] **Critério**: Upload de documento → webhook recebe payload no n8n

### Etapa 7 — Tratamento de Erros e Validação

**Objetivo**: Padronização completa

- [ ] Implementar `GlobalExceptionHandler`
- [ ] Implementar todas as exceções customizadas
- [ ] Adicionar Bean Validation nos DTOs de request
- [ ] Testar todos os cenários de erro
- [ ] **Critério**: Todos os endpoints retornam erros padronizados

### Etapa 8 — Testes de Integração

**Objetivo**: Cobertura de testes ponta a ponta

- [ ] Testcontainers com PostgreSQL + pgvector
- [ ] Testes de integração do fluxo completo de upload
- [ ] Testes de integração do fluxo de pergunta/resposta
- [ ] Testes de health check
- [ ] Testes de concorrência (upload simultâneo)
- [ ] **Critério**: Pipeline CI/CD passa com todos os testes

### Etapa 9 — Observabilidade e Performance

**Objetivo**: Métricas, tracing, tuning

- [ ] Implementar métricas customizadas (Micrometer):
  - Tempo de chunking por documento
  - Tempo de embedding por chunk
  - Tempo de busca vetorial
  - Tempo de resposta do LLM
  - Taxa de erro por operação
- [ ] Configurar métricas do pgvector (tamanho do índice, tempo de query)
- [ ] Ajustar parâmetros do HNSW para performance
- [ ] Cache de embeddings (mesmo texto não gera novo embedding)
- [ ] Rate limiting (por IP / por API key)
- [ ] **Critério**: Dashboard Grafana exibindo métricas principais

### Etapa 10 — Integração Frontend

**Objetivo**: API consumida pelo React existente

- [ ] Ajustar CORS para o domínio do frontend
- [ ] Validar contratos de resposta com a equipe frontend
- [ ] Testar fluxo completo (upload → perguntar → ver fontes)
- [ ] **Critério**: Frontend React exibe documentos, envia perguntas, recebe respostas com fontes

---

## Checklist Consolidado

```
[ ] Etapa 1: Fundação
[ ] Etapa 2: Domínio
[ ] Etapa 3: Persistência
[ ] Etapa 4: Upload e Processamento
[ ] Etapa 5: Pergunta e Resposta (RAG)
[ ] Etapa 6: n8n Webhook
[ ] Etapa 7: Tratamento de Erros
[ ] Etapa 8: Testes de Integração
[ ] Etapa 9: Observabilidade
[ ] Etapa 10: Integração Frontend
```

Cada etapa é **independente** e testável isoladamente. A ordem garante que cada etapa tenha os pré-requisitos da anterior, mas o código é desenvolvido com camadas desacopladas, permitindo troca de implementação (ex: trocar LLM, trocar estratégia de chunking) sem impacto nas outras etapas.
