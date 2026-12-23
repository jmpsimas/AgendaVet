# AgendaVet

Sistema de gestão de consultas veterinárias (projeto de portfólio).

**Em desenvolvimento** — etapa 1: estrutura inicial e banco de dados.

## Banco local

```bash
cp .env.example .env   # defina DB_PASSWORD
docker compose up -d
```

## Testes

Exigem JDK 21 (`JAVA_HOME`); não precisam de Docker.

```bash
cd backend
./mvnw verify
```

Decisões técnicas: [docs/decisoes.md](docs/decisoes.md).
