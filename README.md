# AgendaVet

[![CI](https://github.com/jmpsimas/AgendaVet/actions/workflows/ci.yml/badge.svg)](https://github.com/jmpsimas/AgendaVet/actions/workflows/ci.yml)

Sistema de gestão de consultas veterinárias, com API REST em Java e interface web em React. Projeto de portfólio; todos os dados das imagens são fictícios.

![Painel do dia](docs/screenshots/painel-desktop.png)

| Agenda | Consultas |
|---|---|
| ![Calendário](docs/screenshots/agenda-desktop.png) | ![Pesquisa de consultas](docs/screenshots/consultas-desktop.png) |

<p>
  <img src="docs/screenshots/painel-mobile.png" alt="Painel no celular" width="250">
  <img src="docs/screenshots/agenda-mobile.png" alt="Agenda no celular" width="250">
</p>

## Funcionalidades

- Cadastro e edição de tutores, animais, veterinários e especialidades.
- Agendamento, confirmação, atendimento, reagendamento e cancelamento de consultas.
- Calendário mensal, painel do dia, pesquisa com filtros e histórico de atendimentos.

### Regras de negócio

- Não há consulta no passado.
- O mesmo veterinário ou animal não tem duas consultas sobrepostas, inclusive com requisições simultâneas.
- Status: `AGENDADA → CONFIRMADA → EM_ATENDIMENTO → FINALIZADA`; agendada e confirmada podem ser canceladas.
- Reagendar exige nova confirmação.

## Tecnologias

| Camada | Uso |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Data JPA, Bean Validation, springdoc/OpenAPI, Maven |
| Banco | PostgreSQL 18, Flyway |
| Frontend | React 19, TypeScript, React Router, Vite |
| Testes | JUnit 5, Mockito, PostgreSQL embutido, Vitest, Testing Library |
| Infraestrutura | Docker Compose, GitHub Actions |

## Arquitetura

```
React (127.0.0.1:5173) ──proxy /api──> Spring Boot (127.0.0.1:8080) ──> PostgreSQL

backend: controller → service → repository → domain   (+ dto, exception, config)
```

Os conflitos de horário são checados no serviço, com bloqueio das linhas envolvidas, e garantidos por restrições `EXCLUDE` no banco. Outras escolhas estão em [docs/decisoes.md](docs/decisoes.md).

## Como executar

Requisitos: JDK 21 (`JAVA_HOME`) e Node 24.

**API**, sem Docker e com banco temporário (os dados se perdem ao encerrar):

```bash
cd backend
./mvnw spring-boot:test-run
```

**Interface**, em outro terminal:

```bash
cd frontend
npm ci
npm run dev
```

Acesse <http://127.0.0.1:5173>. O banco começa vazio: cadastre tutor, animal, especialidade e veterinário antes da primeira consulta.

### Com banco persistente (Docker)

```bash
cp .env.example .env              # defina DB_PASSWORD
docker compose up -d
export DB_PASSWORD='a-mesma-senha'
cd backend && ./mvnw spring-boot:run
```

## API

Com a API no ar: [Swagger UI](http://127.0.0.1:8080/swagger-ui/index.html).

| Recurso | Operações |
|---|---|
| `/api/tutores`, `/api/animais`, `/api/veterinarios` | listar, obter, criar, editar |
| `/api/especialidades` | listar, criar |
| `/api/consultas` | pesquisar, obter, agendar |
| `/api/consultas/{id}/...` | `confirmacao`, `inicio`, `finalizacao`, `reagendamento`, `cancelamento` |
| `/api/painel` | totais do dia |

Erros seguem o RFC 9457 (Problem Details). Toda escrita exige `Content-Type: application/json`.

## Testes

```bash
cd backend && ./mvnw verify          # regras, concorrência, persistência e HTTP
cd frontend && npm test && npm run build
```

O backend testa contra um PostgreSQL real embutido, sem Docker.

## Segurança

**Não há autenticação: não exponha a aplicação na internet.** API e interface só escutam na própria máquina. A API recusa nomes de host desconhecidos e exige JSON nas escritas, para reduzir ataques vindos de outros sites abertos no navegador.

## Limitações conhecidas

- Sem usuários, permissões ou trilha de auditoria.
- Sem exclusão de cadastros nem troca de veterinário ao reagendar.
- Os campos de seleção carregam todos os registros, sem busca.
- Não há horário de funcionamento nem bloqueio de agenda do veterinário.
- As telas não têm testes automatizados de ponta a ponta.
- O uso com Docker Compose não foi testado no ambiente de desenvolvimento; o CI valida apenas a sintaxe do arquivo.

## Uso de inteligência artificial

O AgendaVet é um projeto de portfólio desenvolvido com Claude Code (Anthropic), sob minha direção e aprovação. A inteligência artificial foi utilizada na implementação do código, dos testes automatizados e da documentação. O histórico de commits preserva a autoria das contribuições.
