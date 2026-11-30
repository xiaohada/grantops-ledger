# grantops-ledger

JDK 17 + Spring Boot **2.7.18** scaffold for grant / public-goods funding operations.

## Backend style (conventions)

Three-layer flow only: **Controller → Manager → DAO**. Controllers never inject DAOs.

| Piece | Rule |
|-------|------|
| **Entity** | Extends `BaseEntity` with six shared columns: `id`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag`. Mapped with `@Table` / `@Entity` (JPA annotations for metadata; runtime access is JDBC). |
| **DAO** | Extends `BaseSpringJdbcDao`. Dynamic SQL via XsqlBuilder blocks (`/~ ... ~/`) plus `SqlBuildUtils` query prefixes (`S_`, `LK_`, `IN_`, …). Link/association tables use the `link_` prefix (no DB foreign keys). |
| **Manager** | Extends `BaseManager`; owns transactions and orchestration. |
| **Controller** | Extends `BaseSpringController`. API path shape: `/API/{Resource}/{action}` where `{action}` is the method name (`list`, `get`, `save`, `remove`). |
| **Save / update** | Always `PageRequertHelper.getBodyObjectMap` → `resolveSaveId` → **create**: `new Entity()` + `bind` + `initNewEntity` + `save`; **update**: `getById` then `bind` onto the loaded row + `update`. Do not deserialize the body straight into an entity and update. |
| **Pagination** | `start` (0-based offset), `limit`, sort via `ORDERNAME` (camelCase field) + `ORDER` (`asc`/`desc`). |
| **Response** | `Result` / `ListRange` envelope; OpenAPI 3 via springdoc. |
| **Stack** | `rapid-core` SQL generator + dialect, `m-orm-xsqlbuilder`, Spring JDBC / NamedParameterJdbcTemplate, Druid. |

Sample resource: **`GfRound`** → `/API/GfRound/{list,get,save,remove}`.

## Run

```bash
mvn -f D:/tuoda/grantops-ledger spring-boot:run
```

Default profile `h2`, port `9610`. Swagger UI: http://127.0.0.1:9610/swagger-ui.html

MySQL: `--spring.profiles.active=mysql`

Push to GitHub: see [docs/PUSH.md](docs/PUSH.md). Weekly hunt targets: [docs/WEEKLY_TARGETS.md](docs/WEEKLY_TARGETS.md).

## Frontend

Vue 3 + Vite under `web/` (dev proxy to `:9610`).
