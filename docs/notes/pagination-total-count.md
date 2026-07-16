# Note: Paginated user list returns a wrong `total`

Status: **Fixed 2026-07-16** · Created: 2026-07-16

## Context

`GET /api/v1/users/paged` returns a `PagedResponse` whose `data` is correctly scoped to the
caller's children (users where `referredById == callerId`), but whose `total` counts **every
user in the table**. The total therefore does not match the filtered result set, so page
counts / "X of N" indicators computed from it are wrong.

## Where

`src/main/kotlin/data/datasource/UserDataSource.kt` — `findAll(id, pageRequest)`:

```kotlin
val total = UserTable.selectAll().count()                 // counts ALL users
val data = UserTable.selectAll()
    .where { UserTable.referredById eq id }               // but data is scoped to children
    .orderBy(UserTable.createdAt, SortOrder.DESC)
    .limit(pageRequest.limit)
    .offset(pageRequest.offset)
    .map { it.toUser() }
```

## Fix applied

Counted with the same `where` clause used for `data`:

```kotlin
val total = UserTable.selectAll().where { UserTable.referredById eq id }.count()
```

## Related

- The parent → children model is described in [non-admin-status-code.md](non-admin-status-code.md)
  and the user-management fixes applied on 2026-07-16.
