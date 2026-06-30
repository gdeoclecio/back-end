# Checklist Técnica — RAG Assistant API

> **Data de criação:** 30/06/2026
>
> Checklist mestra para acompanhamento do desenvolvimento do projeto. Cada item deve ser marcado conforme for concluído.

---

## Fase 0 — Bootstrap e Configuração

- [ ] Inicializar projeto Spring Boot com Maven
- [ ] Configurar dependências no `pom.xml`
- [ ] Configurar `application.yml` (profiles dev/prod)
- [ ] Configurar conexão PostgreSQL + pgvector
- [ ] Configurar CORS (`CorsConfig`)
- [ ] Configurar OpenAPI / Swagger (`OpenApiConfig`)
- [ ] Configurar Lombok e MapStruct
- [ ] Configurar Hypersistence Utils (JSONB)
- [ ] Verificar compilação e startup da aplicação

## Fase 1 — Domínio (Domain)

- [ ] Criar entidade `Document` com `@Entity`
- [ ] Criar entidade `Chunk` com `@Entity`
- [ ] **Adicionar coluna `embedding` (vector) em Chunk**
- [ ] Criar entidade `Session` com `@Entity`
- [ ] Criar entidade `Message` com `@Entity`
- [ ] Criar enums (`DocumentStatus`, `MessageRole`)
- [ ] Criar value object `Source` (JSONB)
- [ ] Criar repositórios Spring Data JPA
- [ ] Criar serviços de domínio (`DocumentDomainService`, `ChunkingDomainService`, `RelevanceDomainService`)
- [ ] Implementar Domain Events

## Fase 2 — Aplicação (Application)

- [ ] Criar DTOs de requisição e resposta
- [ ] Criar mappers MapStruct
- [ ] Criar `DocumentService`
- [ ] Criar `SessionService`
- [ ] Criar `MessageService`
- [ ] Criar `ChunkService`
- [ ] Criar porta de saída `ChunkPostProcessor`
- [ ] Implementar validações com Bean Validation
- [ ] Adicionar paginação nas listagens
- [ ] Adicionar suporte `@Async` para processamento em background

## Fase 3 — Controllers (API REST)

- [ ] Criar `DocumentController` (upload, listar, deletar, chunks)
- [ ] Criar `SessionController` (CRUD de sessões)
- [ ] Criar `MessageController` (enviar mensagens)
- [ ] **Criar `HealthController`** (health check)
- [ ] Implementar tratamento global de exceções (`@RestControllerAdvice`)
- [ ] Documentar endpoints com OpenAPI annotations
- [ ] Testar manualmente todos os endpoints

## Fase 4 — Infraestrutura

### 4.1 Parsing de Documentos

- [ ] Criar interface `DocumentParser`
- [ ] Implementar `PdfParser` (Apache PDFBox)
- [ ] Implementar `DocxParser` (Apache POI)
- [ ] Implementar `TxtParser`
- [ ] Criar `DocumentParserFactory`
- [ ] Integrar parsers no pipeline de upload

### 4.2 Armazenamento de Arquivos

- [ ] Criar `FileStorageService`
- [ ] Implementar storage local (filesystem)
- [ ] Implementar storage opcional (S3)
- [ ] Integrar com DocumentService

### 4.3 Embeddings

- [ ] **Reabilitar Spring AI auto-config (remover excludes do application.yml)**
- [ ] **Configurar OpenAI API Key (variável de ambiente)**
- [ ] Criar `EmbeddingService`
- [ ] Implementar geração de embeddings batch
- [ ] Integrar com pipeline de upload

### 4.4 Busca Vetorial (pgvector)

- [ ] **Garantir coluna `vector` em Chunk**
- [ ] Implementar consulta de similaridade (`ORDER BY embedding <=> ?`)
- [ ] Implementar busca híbrida (similaridade + metadados)
- [ ] Integrar busca no MessageService

### 4.5 LLM Client

- [ ] Criar `LlmClient`
- [ ] Configurar `ChatClient` do Spring AI
- [ ] Definir prompt templates (system, user, contexto RAG)
- [ ] Implementar parsing da resposta com Sources
- [ ] Adicionar suporte a streaming

### 4.6 Webhook

- [ ] Definir eventos e payloads
- [ ] Criar `WebhookNotifier`
- [ ] Implementar retry com backoff exponencial
- [ ] Implementar assinatura HMAC
- [ ] Integrar com pipeline de documentos
- [ ] Configurar WebClient

## Fase 5 — Pipeline RAG (Integração)

- [ ] Pipeline completo: upload → parser → chunk → embedding → store
- [ ] Pipeline de consulta: pergunta → query embedding → busca → contexto → LLM → resposta
- [ ] Tratamento de erros em cada etapa
- [ ] Logging estruturado (Logstash)
- [ ] Métricas de desempenho (Actuator + Micrometer)
- [ ] Health check do pipeline

## Fase 6 — Testes

- [ ] Configurar Testcontainers (PostgreSQL + pgvector)
- [ ] Testes unitários: services, mappers, validators
- [ ] Testes de integração: repositórios, pipeline RAG
- [ ] Testes de API: controllers
- [ ] Cobertura mínima definida (ex.: 80%)
- [ ] Testes de carga (k6 ou Gatling)

## Fase 7 — Documentação e Finalização

- [ ] Revisar e completar `docs/` (esta checklist + prompts + arquitetura)
- [ ] Documentar setup local (README)
- [ ] Configurar CI/CD (GitHub Actions)
- [ ] Revisar segurança (senhas, API keys, CORS)
- [ ] Tag de release (v1.0.0)
