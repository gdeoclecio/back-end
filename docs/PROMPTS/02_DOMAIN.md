# 02 — Domain

## Objetivo

Documentar os prompts usados para modelar e implementar a camada de domínio: entidades JPA, value objects, enums, repositórios e serviços de domínio.

## Data de criação

30/06/2026

## Descrição

Esta camada contém as entidades puras do negócio (`Document`, `Chunk`, `Session`, `Message`), seus respectivos enums (`DocumentStatus`, `MessageRole`), o value object `Source`, os repositórios Spring Data JPA e os futuros serviços de domínio (`DocumentDomainService`, `ChunkingDomainService`, `RelevanceDomainService`). Também inclui a definição de tipos personalizados para pgvector e suporte a JSONB via Hypersistence Utils.

---

## Histórico de Prompts

| Data | Versão | Descrição |
|------|--------|-----------|
|      |        |           |

---

## Espaço reservado para prompts futuros

<!--
Adicione aqui prompts relacionados a:
- Criação/ajuste de entidades e relacionamentos
- Adição da coluna embedding (vector) na entidade Chunk
- Criação de Domain Services
- Implementação de Domain Events
- Value objects (Email, ChunkMetadata, etc.)
- Migrations com Flyway
-->
