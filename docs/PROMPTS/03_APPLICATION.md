# 03 — Application

## Objetivo

Registrar os prompts relativos à camada de aplicação: DTOs, mappers (MapStruct), serviços de aplicação (`DocumentService`, `SessionService`, `MessageService`, `ChunkService`) e portas de saída (ex.: `ChunkPostProcessor`).

## Data de criação

30/06/2026

## Descrição

A camada de Application orquestra os casos de uso do sistema. Contém os DTOs de requisição e resposta, as interfaces de porta (outbound ports) que definem contratos com a infraestrutura, e os serviços que coordenam as operações expostas pelos controllers. Utiliza MapStruct para conversão entre entidades e DTOs.

---

## Histórico de Prompts

| Data | Versão | Descrição |
|------|--------|-----------|
|      |        |           |

---

## Espaço reservado para prompts futuros

<!--
Adicione aqui prompts relacionados a:
- Novos DTOs e mappers
- Novas portas de saída (outbound ports)
- Ajustes em serviços de aplicação
- Validações com Bean Validation
- Paginação em listagens
- Processamento assíncrono (@Async, @EventListener)
-->
