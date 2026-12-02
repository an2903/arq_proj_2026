# Trokr

Plataforma de trocas colaborativas: usuários cadastram itens (produtos, serviços ou experiências) que oferecem e propõem trocas entre si por meio de créditos, sem dinheiro envolvido.

## Stack e Arquitetura

- **Java 21** + **Spring Boot**
- **Maven** (com Maven Wrapper, `mvnw`/`mvnw.cmd`)
- **Spring Web, Spring Data JPA, Spring Data MongoDB, Bean Validation, Springdoc OpenAPI (Swagger UI)**
- **PostgreSQL 16** (dados transacionais: usuários, itens, propostas, histórico e avaliações)
- **MongoDB 4.4** (auditoria, eventos de log e notificações pendentes)
- **Arquitetura:** Monolito Modular com portas e adaptadores (`NotificacaoPort`), máquina de estados para propostas, eventos de domínio e padrões de resiliência (*Retry* e *Circuit Breaker* via Decorator). As decisões arquiteturais estão documentadas em `docs/adr/`.

## Como subir o ambiente

Pré-requisito: Docker e Docker Compose instalados. Não é necessário ter Java ou Maven instalados na máquina — tudo é compilado dentro do container.

```bash
docker compose up -d --build