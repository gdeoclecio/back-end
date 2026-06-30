# 06 — RAG Pipeline

## Objetivo

Documentar os prompts dedicados à construção do pipeline RAG (Retrieval-Augmented Generation): chunking, embedding, indexação vetorial, busca por similaridade e integração com o LLM.

## Data de criação

30/06/2026

## Descrição

O pipeline RAG é o coração do projeto. Envolve:

1. **Parsing**: extração de texto de documentos (PDF, DOCX, TXT)
2. **Chunking**: divisão do texto em pedaços menores (Chunk) com metadados
3. **Embedding**: geração de vetores de embedding via OpenAI API para cada chunk
4. **Armazenamento vetorial**: persistência dos vetores na coluna `embedding` (pgvector) da tabela `document_chunks`
5. **Busca por similaridade**: consulta SQL com `ORDER BY embedding <=> ? LIMIT k` para recuperar chunks relevantes
6. **Contextualização**: montagem do prompt com os chunks recuperados como contexto
7. **Geração**: chamada ao LLM com o prompt enriquecido

---

## Histórico de Prompts

| Data | Versão | Descrição |
|------|--------|-----------|
|      |        |           |

---

## Espaço reservado para prompts futuros

<!--
Adicione aqui prompts relacionados a:
- Algoritmo de chunking (tamanho, overlap, estratégia)
- Estratégia de embedding (modelo, dimensão, batch)
- Query embedding e busca híbrida
- Re-ranking dos resultados
- Prompt templates para diferentes tipos de pergunta
- Avaliação de qualidade (retrieval metrics)
-->
