# ReciclaBairro

API REST para gerenciamento de coletas seletivas e bonificação por reciclagem.

Projeto Integrador — 2º período de ADS | FICR.

## Tecnologias

Java 21, Spring Boot, Maven, SQL Server, Docker e Swagger.

## Como executar

1. Clone o repositório.
2. Copie `.env.example` para `.env` e altere as senhas.
3. Com o Docker aberto, execute:

```bash
docker compose up --build
```

Swagger: http://localhost:8080/swagger-ui/index.html

Acesso administrativo: `admin@reciclabairro.local`, com a senha `ADMIN_PASSWORD` definida no `.env`.
