# Architecture

## Layers

```
Controller  →  Manager  →  DAO
```

Controllers must not depend on DAOs.

### Entity

- Subclass `BaseEntity`.
- Shared columns: `id`, `create_by`, `create_time`, `update_by`, `update_time`, `del_flag` (`0` active, `2` soft-deleted).
- Declare physical table with `@Table(name = "...")`.
- Business fields use camelCase in Java; JDBC maps to snake_case columns.

### DAO

- Subclass `BaseSpringJdbcDao<E, Long>`.
- Implement `getEntityClass()`.
- Build list SQL from `baseActiveSelectSql()` (respects `del_flag`) plus optional `/~ ... ~/` fragments and `SqlBuildUtils.buildQueryConditions(...)`.
- Many-to-many uses `link_{left}_{right}` tables; prefix comes from `spring.datasource.primary.linkTablePrefix` (default `link_`).

### Manager

- Subclass `BaseManager<E, Long>`.
- Expose `getEntityDao()`; keep `@Transactional` boundaries here.

### Controller

- Subclass `BaseSpringController`.
- Map class to `/API/{Name}`; map methods to `/{methodName}`.
- List: `PageRequertHelper.createPageRequest(request, DEFAULT_SORT)` then Manager `findPage`.
- Save/update binding rules (mandatory):

```text
merged = getBodyObjectMap(request)
id = resolveSaveId(request, merged)
if id blank:
  entity = new E()
  bind(request, entity, merged)
  initNewEntity(entity)
  manager.save(entity)
else:
  entity = manager.getById(id)   # load first
  bind(request, entity, merged)
  manager.update(entity)
```

`bind` skips pagination/auth noise (`start`, `limit`, `ORDER` / `ORDERNAME`, nested maps, etc.).

## Dependencies (ORM / SQL)

- `com.googlecode.rapid-framework:rapid-core:4.0.5` — dialect, page model, metadata SQL generator
- `com.moolbuy:m-orm-xsqlbuilder:1.0.1` — `/~ ~/` dynamic SQL
- Spring Boot JDBC + JPA annotations + Druid

## Scaffold stubs

| Type | Role |
|------|------|
| `RedisUtils` | No-op session helper so controllers compile without Redis |
| `PermissionService` / `SysUser` | No-op field-permission / current-user hooks |

Replace stubs when wiring real auth.
