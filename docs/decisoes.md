# Decisões

| Decisão | Motivo |
|---|---|
| Monólito em camadas (`controller`, `service`, `repository`, `domain`, `dto`, `exception`, `config`) | Escala de uma clínica; sem necessidade de distribuição. |
| Java 21, Spring Boot 4.2.1, springdoc 3.3.0, PostgreSQL 18 | Versões estáveis compatíveis entre si em 12/2026. |
| Restrições `EXCLUDE` no banco para veterinário e animal | Checagem só na aplicação falha com requisições concorrentes. |
| Intervalo `[inicio, fim)` | Consultas consecutivas são permitidas. |
| `timestamptz` (UTC) e fuso da clínica configurável | "Consultas do dia" depende do fuso local. |
| PostgreSQL embutido (zonky) nos testes | Banco real sem exigir Docker. |
| Sem autenticação nesta versão | Fora do escopo; a aplicação é de uso local e não deve ser exposta na internet. |

Status: `AGENDADA → CONFIRMADA → EM_ATENDIMENTO → FINALIZADA`; `AGENDADA` e `CONFIRMADA` podem ir para `CANCELADA`.

## Regras
- Reagendar (só `AGENDADA`/`CONFIRMADA`) volta a consulta para `AGENDADA`.
- Duração padrão de 30 min (10 a 240).
- Agendamento bloqueia veterinário e depois animal (`FOR UPDATE`, ordem fixa); as restrições `EXCLUDE` são a última barreira.
- Painel: "pendentes" são as consultas do dia não finalizadas nem canceladas.
- API sem autenticação: só `localhost`, host conferido e JSON obrigatório nas escritas (CSRF e DNS rebinding).
