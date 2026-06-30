# Development Roadmap — RAG Assistant API

> **Data de criação:** 30/06/2026
>
> Roadmap completo do projeto, organizado em fases sequenciais. Cada fase pode conter marcos (milestones) e entregas identificáveis.

---

## Fase 0 — Bootstrap e Fundação

### Objetivo
Inicializar o projeto, configurar dependências, banco de dados e perfis de ambiente.

### Etapas
1. Spring Boot Initializr + Maven (`pom.xml`)
2. Configuração de perfis (`dev`, `prod`) com `application.yml`
3. Conexão PostgreSQL + pgvector
4. CORS e OpenAPI
5. Lombok, MapStruct, Hypersistence Utils

### Critérios de aceite
- Aplicação sobe sem erros em `dev` e `prod`
- Swagger UI acessível em `/api/v1/swagger-ui.html`

### Status
✅ Concluído

---

## Fase 1 — Domínio (Domain Layer)

### Objetivo
Modelar as entidades de negócio, repositórios e regras de domínio.

### Etapas
1. Entidades: `Document`, `Chunk`, `Session`, `Message`
2. Enums: `DocumentStatus`, `MessageRole`
3. Value objects: `Source`
4. Relacionamentos JPA (`@OneToMany`, `@ManyToOne`)
5. Suporte a JSONB com Hypersistence
6. Repositórios Spring Data JPA
7. Serviços de domínio com regras de negócio

### Critérios de aceite
- Entidades mapeiam corretamente para as tabelas do banco
- Relacionamentos funcionam (FK, cascade, lazy loading)
- Enums persistem como strings no banco

### Status
✅ Entidades, enums, VOs e repositórios criados
⬜ Serviços de domínio e Domain Events pendentes

---

## Fase 2 — Aplicação (Application Layer)

### Objetivo
Implementar os casos de uso da aplicação: DTOs, mappers, serviços de aplicação e portas de saída.

### Etapas
1. DTOs de requisição e resposta
2. Mappers MapStruct (Entity ↔ DTO)
3. Serviços: `DocumentService`, `SessionService`, `MessageService`, `ChunkService`
4. Porta de saída: `ChunkPostProcessor`
5. Validações com Bean Validation
6. Paginação nos endpoints de listagem
7. Processamento assíncrono (`@Async`)

### Critérios de aceite
- CRUD de documentos, sessões e mensagens funcionando
- Conversão correta entre entidades e DTOs
- Validações retornam 400 com mensagens claras

### Status
✅ DTOs, mappers, serviços e porta criados
⬜ Paginação e @Async pendentes

---

## Fase 3 — Controllers (API REST)

### Objetivo
Expor os endpoints REST da API com documentação OpenAPI e tratamento de erros.

### Etapas
1. `DocumentController`: POST upload, GET list, GET by id, DELETE, GET chunks
2. `SessionController`: POST, GET list, GET by id, DELETE
3. `MessageController`: POST message, GET messages
4. `HealthController`: health check endpoints
5. Tratamento global de exceções
6. Documentação OpenAPI

### Critérios de aceite
- Todos os endpoints documentados e funcionais
- Tratamento de erros consistente (ErrorResponse)
- CORS configurado para origens permitidas

### Status
✅ Controllers principais criados
⬜ HealthController pendente

---

## Fase 4 — Infraestrutura (Infrastructure Layer)

### Objetivo
Implementar os adaptadores de saída: parsing, file storage, embeddings, LLM, webhook.

### Subfase 4.1 — Parsing de Documentos
- [ ] Parser para PDF (Apache PDFBox)
- [ ] Parser para DOCX (Apache POI)
- [ ] Parser para TXT
- [ ] `DocumentParserFactory`

### Subfase 4.2 — Armazenamento de Arquivos
- [ ] `FileStorageService` (local)
- [ ] Suporte opcional a S3

### Subfase 4.3 — Embeddings e Busca Vetorial
- [ ] Reabilitar Spring AI (`application.yml`)
- [ ] Configurar OpenAI API Key
- [ ] `EmbeddingService` (OpenAI)
- [ ] Coluna `embedding` (vector) em Chunk
- [ ] Consulta de similaridade com pgvector

### Subfase 4.4 — LLM Client
- [ ] `LlmClient` com Spring AI ChatClient
- [ ] Prompt templates para RAG
- [ ] Streaming

### Subfase 4.5 — Webhook
- [ ] `WebhookNotifier` com WebClient
- [ ] Retry com backoff exponencial
- [ ] Assinatura HMAC

### Status
⬜ Nenhuma implementação iniciada (diretórios vazios)

---

## Fase 5 — Pipeline RAG (Integração)

### Objetivo
Integrar todas as peças no pipeline completo de Retrieval-Augmented Generation.

### Etapas
1. Pipeline de ingestão: upload → parser → chunk → embedding → pgvector
2. Pipeline de consulta: pergunta → embedding → busca → contexto → LLM → resposta formatada
3. Logging estruturado (Logstash)
4. Métricas e health check do pipeline

### Critérios de aceite
- Upload de documento dispara todo o pipeline automaticamente
- Perguntas do usuário retornam respostas com contexto dos documentos
- Fontes (Sources) são incluídas na resposta

### Status
⬜ Não iniciado

---

## Fase 6 — Testes

### Objetivo
Garantir a qualidade do software com testes automatizados em múltiplos níveis.

### Etapas
1. Configurar Testcontainers (pgvector)
2. Testes unitários (JUnit 5 + Mockito)
3. Testes de integração (repositórios, pipeline RAG)
4. Testes de API (controllers)
5. Testes de carga (k6 ou Gatling)

### Critérios de aceite
- Cobertura mínima de 80%
- Pipeline CI/CD rodando testes automaticamente
- Testes de carga sem degradação significativa

### Status
⬜ Não iniciado

---

## Fase 7 — Finalização e Deploy

### Objetivo
Preparar o projeto para produção: documentação, CI/CD, segurança e release.

### Etapas
1. Completar documentação em `docs/`
2. Configurar GitHub Actions (CI/CD)
3. Revisão de segurança (API keys, CORS, webhook HMAC)
4. Docker Compose para ambiente local
5. Tag de release `v1.0.0`

### Critérios de aceite
- Documentação completa e atualizada
- CI/CD buildando e testando a cada push
- Deploy funcional em ambiente de produção

### Status
⬜ Não iniciado

---

## Resumo Visual

```
Fase 0 ████████████████████████████████ 100%
Fase 1 ████████████████░░░░░░░░░░░░░░░░  55%
Fase 2 ████████████░░░░░░░░░░░░░░░░░░░░  40%
Fase 3 ██████████████████░░░░░░░░░░░░░░  70%
Fase 4 ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   0%
Fase 5 ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   0%
Fase 6 ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   0%
Fase 7 ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   0%
```

---

## Próximos Marcos (Immediate Next Steps)

1. **Adicionar coluna `embedding` (vector) na entidade `Chunk`**
2. **Reabilitar Spring AI auto-config e configurar OpenAI API Key**
3. **Criar `HealthController`**
4. **Implementar `@EnableAsync` e tornar upload assíncrono**
5. **Implementar parsers (PDF, DOCX, TXT) e `FileStorageService`**
