# Life Organizer — Backend

Sistema pessoal para organizar a vida: finanças, manutenção de veículos, hidratação e esportes (com heatmap de consistência estilo GitHub).
Hoje é **monousuário**, mas o objetivo é ter vários usuários no futuro. Esta fase cobre **apenas o backend** (API REST). As telas estão sendo desenhadas no Google Stitch e serão integradas depois.

## Stack
- Java 21, Spring Boot 4.2 (Spring Web MVC, Data JPA, Validation), Maven (`mvnw`)
- Flyway para migrations (`src/main/resources/db/migration`)
- H2 em arquivo no dev (`./data/life-organizer`, ignorado no git). Os testes usam H2 em memória (`src/test/resources/application.yml`)
- JUnit 5 + Mockito + AssertJ, com MockMvc nos testes de integração

## Como rodar
```bash
./mvnw test              # roda todos os testes
./mvnw spring-boot:run   # sobe em http://localhost:8080
```
Console do H2 no dev: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/life-organizer`, usuário `sa`, sem senha).

## Convenções (seguir sempre)
- **Arquitetura: categoria → camadas** (`com.lifeorganizer`). Cada categoria (domínio) tem as próprias camadas:
  ```
  finance/ | vehicle/ | hydration/ | sport/
  ├── controller/      REST: recebe a request, valida (@Valid) e delega ao service
  ├── service/         regras de negócio e transações (+ lógica pura, ex.: sport/service/StreakCalculator)
  ├── repository/      interfaces Spring Data JPA
  ├── entity/          entidades JPA
  ├── enums/           enums do domínio (só quando houver)
  └── dto/
      ├── request/     records de entrada (com Bean Validation)
      └── response/    records de saída (com fromEntity)
  exception/           (raiz) GlobalExceptionHandler, ResourceNotFoundException, ApiErrorResponse
  config/              (raiz) beans de configuração (ClockConfig)
  ```
  Fluxo: `controller → service → repository`. O controller nunca acessa o repository diretamente.
  Uma categoria só usa outra através do **service** dela, nunca pelo repository alheio.
  Nova categoria = nova pasta com as mesmas camadas. Código comum a várias categorias fica na raiz (`exception/`, `config/`).
  Os testes espelham a estrutura: `src/test/.../<categoria>/service` (unitários com Mockito) e `src/test/.../<categoria>/controller` (integração com MockMvc).
  Nomes de arquivo seguem o domínio: `<Dominio>Controller`, `<Dominio>Service`, `<Dominio>Request`, `<Dominio>Response`.
- **Entidade nunca sai da API**: request e response são `record`s em `dto/request` e `dto/response`. As responses têm `fromEntity(...)`.
- Entidades: construtor `protected` vazio (exigido pelo JPA), construtor público completo, getters e métodos de negócio com nome claro (`updateDetails`, `advanceMileageTo`). Não usar setters genéricos.
- Regras de negócio ficam no **Service**. O Controller só delega.
- Recurso inexistente → `ResourceNotFoundException` (404). Erro de validação → 400 com `fieldErrors`. Tudo isso é tratado em `exception/GlobalExceptionHandler`.
- Código que depende de "hoje" recebe o `Clock` injetado (`config/ClockConfig`), para os testes usarem um relógio fixo.
- Lógica pura e complexa vai para uma classe sem dependências (ex.: `sport/service/StreakCalculator`).
- Dinheiro usa `BigDecimal`.
- Schema só muda via **nova** migration `V{n}__descricao.sql`. Nunca editar uma migration que já foi aplicada. O Hibernate roda com `ddl-auto: validate`.
- Nomes de código em inglês, claros e sem abreviações. Toda funcionalidade nova vem com teste unitário do service e teste de integração do controller.
- **A cada nova funcionalidade: adicionar um savepoint abaixo.**

## Módulos e endpoints

### Finanças — `/api/finance`
| Método | Rota | Descrição |
|---|---|---|
| POST | `/transactions` | cria transação (`type` INCOME/EXPENSE, `category`, `amount`, `transactionDate`, `description`) |
| GET | `/transactions?month=2026-12` | lista (o `month` é opcional) |
| GET/PUT/DELETE | `/transactions/{id}` | detalhe, edição e remoção |
| GET | `/summary?month=2026-12` | total de receitas, de despesas e saldo do mês |

### Veículos — `/api/vehicles`
| Método | Rota | Descrição |
|---|---|---|
| POST/GET | `/` | cria e lista veículos (`nickname`, `model`, `licensePlate`, `currentMileageKm`) |
| GET/PUT/DELETE | `/{vehicleId}` | detalhe, edição e remoção (as manutenções são apagadas em cascata) |
| POST/GET | `/{vehicleId}/maintenance` | registra e lista o histórico (`type`, `serviceDate`, `mileageKm`, `cost`, `nextServiceMileageKm`, `nextServiceDate`) |
| DELETE | `/{vehicleId}/maintenance/{recordId}` | remove um registro |
| GET | `/{vehicleId}/maintenance/due` | manutenções vencidas (OVERDUE) ou próximas (UPCOMING) |

Regras:
- Registrar uma manutenção com km maior que o atual **avança** o hodômetro do veículo. O hodômetro nunca volta.
- O cálculo de "due" usa o registro **mais recente de cada tipo**. OVERDUE quando `remainingKm <= 0` ou a data já passou. UPCOMING quando faltam ≤ 1000 km ou ≤ 30 dias.

### Hidratação — `/api/hydration`
| Método | Rota | Descrição |
|---|---|---|
| POST | `/intakes` | registra ingestão (`amountMl`, `consumedAt`; sem `consumedAt`, usa a hora atual) |
| DELETE | `/intakes/{id}` | remove um registro |
| GET | `/daily?date=2026-12-06` | total do dia, meta, `goalPercentage`, `goalReached` e registros (sem `date`, usa hoje) |
| GET/PUT | `/goal` | consulta e altera a meta diária (`dailyGoalMl`, padrão 2000) |

A meta fica numa tabela de linha única (`hydration_goal`, id=1, criada na V3).

### Esportes — `/api/sports`
| Método | Rota | Descrição |
|---|---|---|
| POST | `/activities` | registra atividade (`sportName` livre, `durationMinutes`, `activityDate`, `notes`) |
| GET | `/activities?startDate=&endDate=` | lista (o filtro é opcional) |
| DELETE | `/activities/{id}` | remove |
| GET | `/consistency?year=2026` | heatmap: 1 item por dia do ano (`activityCount`, `totalMinutes`, `intensityLevel` 0–4), mais `totalActiveDays`, `currentStreakDays` e `longestStreakDays` |

Regras:
- Intensidade pela soma de minutos do dia: 0 = nada, 1 = <30, 2 = 30–59, 3 = 60–89, 4 = 90+.
- Os streaks consideram **todo o histórico**, não só o ano pedido. O streak atual continua vivo se ontem teve atividade e hoje ainda não.

## Exemplos (curl)
```bash
curl -X POST localhost:8080/api/finance/transactions -H "Content-Type: application/json" \
  -d '{"type":"EXPENSE","category":"FOOD","amount":85.90,"transactionDate":"2026-12-06","description":"Mercado"}'
curl "localhost:8080/api/finance/summary?month=2026-12"

curl -X POST localhost:8080/api/vehicles -H "Content-Type: application/json" \
  -d '{"nickname":"Carro","model":"Onix 1.0","licensePlate":"ABC1D23","currentMileageKm":30000}'
curl -X POST localhost:8080/api/vehicles/1/maintenance -H "Content-Type: application/json" \
  -d '{"type":"OIL_CHANGE","serviceDate":"2026-12-01","mileageKm":30000,"cost":180,"nextServiceMileageKm":35000,"nextServiceDate":"2027-06-01"}'
curl localhost:8080/api/vehicles/1/maintenance/due

curl -X POST localhost:8080/api/hydration/intakes -H "Content-Type: application/json" -d '{"amountMl":500}'
curl localhost:8080/api/hydration/daily

curl -X POST localhost:8080/api/sports/activities -H "Content-Type: application/json" \
  -d '{"sportName":"Corrida","durationMinutes":40,"activityDate":"2026-12-06"}'
curl "localhost:8080/api/sports/consistency?year=2026"
```

## Próximos passos (backlog)
- Multiusuário: entidade `User`, autenticação (Spring Security + JWT) e `user_id` em todas as tabelas, via nova migration. A meta de hidratação passa a ser por usuário.
- Trocar o H2 por PostgreSQL (as migrations já usam SQL compatível) e criar perfis `dev`/`prod`.
- Integrar com as telas do Google Stitch e configurar CORS.
- Ideias: orçamento por categoria, registro de abastecimento/consumo do carro, metas semanais de esporte.

## Savepoints
| # | Data | Funcionalidade | Migration | Testes |
|---|---|---|---|---|
| 1 | 2026-12-06 | Setup: projeto Spring Boot, H2 + Flyway, `GlobalExceptionHandler`, `ClockConfig` | — | contexto sobe |
| 2 | 2026-12-06 | Finanças: CRUD de transações + resumo mensal | V1 | `FinancialTransactionServiceTest`, `FinancialTransactionControllerTest` |
| 3 | 2026-12-06 | Veículos: CRUD, histórico de manutenção, manutenções vencidas/próximas | V2 | `MaintenanceServiceTest`, `VehicleControllerTest` |
| 4 | 2026-12-06 | Hidratação: registros, meta diária, progresso do dia | V3 | `HydrationServiceTest`, `HydrationControllerTest` |
| 5 | 2026-12-06 | Esportes: atividades, heatmap anual, streaks | V4 | `StreakCalculatorTest`, `SportActivityServiceTest`, `SportActivityControllerTest` |
| 6 | 2026-12-07 | Refatoração: pacotes por funcionalidade → arquitetura em camadas (controller, service, repository, entity, enums, dto/request, dto/response, exception, config). Sem mudança de comportamento | — | os mesmos 29 |
| 7 | 2026-12-07 | Refatoração: camadas agrupadas por categoria (`<categoria>/controller`, `/service`, `/repository`, `/entity`, `/enums`, `/dto/request`, `/dto/response`) + `exception/` e `config/` na raiz. Sem mudança de comportamento | — | os mesmos 29 |

Estado atual: **29 testes, todos passando** (`./mvnw test`).
