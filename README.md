# AgendaVet

Sistema de gestão de consultas veterinárias (projeto de portfólio).

**Em desenvolvimento** — API REST pronta; interface web a seguir.

## Executar a API

Exige JDK 21 (`JAVA_HOME`). Sem Docker, com banco temporário:

```bash
cd backend
./mvnw spring-boot:test-run
```

Documentação: <http://127.0.0.1:8080/swagger-ui/index.html>

Com o banco do Docker, exporte `DB_PASSWORD` (a mesma do `.env`) e use `./mvnw spring-boot:run`.

## Banco local com Docker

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
