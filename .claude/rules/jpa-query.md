---
paths:
  - "erp/**/*.java"
  - "gacha/**/*.java"
  - "common-jpa/**/*.java"
  - "common-web/**/*.java"
---

# JPA Query Standards

## Scope

These rules apply to `erp`, `gacha`, and the shared libraries they use (`common-jpa`, `common-web`).

Learning demo modules are out of scope.

Do not introduce JPA into modules using other persistence technologies unless explicitly requested.

## Query Architecture

Choose the approach by the number of optional filters:

- One keyword over one column: a derived query such as `findByNameContainingIgnoreCase(String name, Pageable pageable)` is sufficient. This is what `scripts/gen-erp-module.sh` generates.
- Two or more optional filters, or one keyword over several columns: use a Spring Data JPA Specification.

When a derived-query search needs a second filter, move it to a Specification instead of adding another derived method.

Separate query responsibilities into:

- SearchRequest: defines search criteria.
- Specifications: constructs query predicates.
- SpecBuilder: provides reusable fluent filter methods.
- Specs: provides reusable Criteria API utilities.
- DAO (`{Entity}Dao`): executes queries.
- Service: coordinates query execution and response mapping.
- Mapper: converts entities into response DTOs.

## Service Layer Rules

- Keep search methods concise.
- Do not construct Criteria API predicates inside services.
- Do not implement dynamic filtering using multiple conditional statements in services.
- Delegate filter construction to dedicated Specification classes.
- Sanitize pageable parameters using an explicit sorting allowlist.
- Return response DTOs instead of exposing JPA entities.
- Reuse existing pagination and mapping utilities.

Preferred implementation:

```java
public PageResponse<ContactResponse> search(
        ContactSearchRequest request,
        Pageable pageable) {

    Page<Contact> page = contactDao.findAll(
            ContactSpecifications.from(request),
            PageableSupport.sanitize(pageable, SORTABLE_FIELDS));

    return PageResponse.from(page, ContactMapper::toResponse);
}
```

## Specification Rules

- Create a dedicated `{Entity}Specifications` class for dynamic searches.
- Declare Specification utility classes as `final`.
- Use private constructors to prevent instantiation.
- Provide a static `from(SearchRequest request)` method.
- Use the existing `SpecBuilder` for common filtering conditions.
- Use `Specs` for reusable Criteria API operations.
- Extract complex predicates into private methods.
- Keep Specification classes focused on query construction.
- Do not introduce business logic into Specification classes.
- Do not duplicate existing predicate utilities.

Preferred implementation:

```java
public final class ContactSpecifications {

    private ContactSpecifications() {
    }

    public static Specification<Contact> from(
            ContactSearchRequest request) {

        return SpecBuilder.<Contact>of()
                .eq("contactType", request.contactType())
                .like("contactName", request.contactName())
                .eq("status", request.status())
                .eq("organizationId", request.organizationId())
                .and(keyword(request.keyword()))
                .between(
                        "creditLimit",
                        request.creditLimitFrom(),
                        request.creditLimitTo())
                .dayRange(
                        "createTime",
                        request.createdFrom(),
                        request.createdTo())
                .build();
    }
}
```

## Dynamic Filtering

- Ignore absent optional filters.
- Ignore blank search strings when appropriate.
- Preserve valid boolean values, including `false`.
- Preserve valid numeric values, including zero.
- Use reusable methods for equality, LIKE, IN, range, and date filtering.
- Validate invalid range boundaries.
- Define consistent date and time boundary semantics.
- Escape LIKE wildcard characters when literal matching is required.
- Do not concatenate user input into SQL or JPQL.

## Specification Builder

Reuse the existing `SpecBuilder` implementation.

Preferred operations include:

- `eq`
- `like`
- `likeAny`
- `in`
- `between`
- `dayRange`
- `and`
- `build`

Inspect the actual builder implementation before using these methods.

If a reusable operation is missing, extend the shared builder when appropriate instead of duplicating predicate construction across multiple modules.

Do not create a separate Specification Builder for each entity.

## Complex Query Conditions

Use dedicated private Specification methods for:

- Multi-column keyword searches.
- Relationship-based filters.
- EXISTS and NOT EXISTS predicates.
- Correlated subqueries.
- Complex AND/OR conditions.

Prefer EXISTS when filtering by the existence of related records without requiring their data in the result.

Use JOIN when required by the query semantics.

Do not introduce unnecessary joins.

For a keyword over columns of the entity itself, use `SpecBuilder.likeAny` instead of a private method.

Use `Specs.exists` for correlated EXISTS subqueries. Example adapted from `ContactSpecifications`:

```java
private static Specification<Contact> organizationName(String keyword) {
    String pattern = Specs.pattern(keyword);

    if (pattern == null) {
        return null;
    }

    return (root, query, cb) -> Specs.exists(
            query, cb, Organization.class,
            (organization, builder) -> builder.and(
                    builder.equal(
                            organization.get("id"),
                            root.get("organizationId")),
                    Specs.likeLower(
                            builder, organization.get("name"), pattern)));
}
```

Return `null` when the filter is absent. `SpecBuilder.and` ignores it.

## Repository Rules

Name repositories `{Entity}Dao`. Those supporting dynamic searches should implement:

```java
public interface ContactDao
        extends JpaRepository<Contact, Long>,
                JpaSpecificationExecutor<Contact> {
}
```

- Use standard repository methods for simple queries.
- Use Specifications for dynamic filtering.
- Avoid creating multiple derived query methods for combinations of optional filters.
- Do not use native SQL or JPQL for ordinary dynamic searches when Specifications are sufficient.

## Pagination and Sorting

- Use `Pageable` for searches and for lists that can grow. See Non-paginated Lists for the exceptions.
- Use an explicit sorting allowlist.
- Reuse `PageableSupport.sanitize()` where available.
- The maximum page size is 100, set by `spring.data.web.pageable.max-page-size` in each module's `application.yml`. It applies only to `Pageable` parameters; validate custom `limit` parameters explicitly.
- Ensure deterministic sorting.
- Verify pagination and count-query correctness when joins or subqueries are introduced.
- Do not load all records into memory and paginate manually.

## Non-paginated Lists

Not every list needs pagination. Return `ApiResponse<List<T>>` without `Pageable` when the client needs the whole list and its size is bounded:

- Option APIs that fill a dropdown, select, or filter.
- Fixed or small reference data, such as statuses and types.
- Children bounded by their parent, such as the rarity rates of a banner.
- "Latest N" lists with a validated `limit`.

Rules for option APIs:

- Return a small DTO with only what the control needs, such as `id`, `code`, and `name`. Do not reuse the full response DTO.
- Select only those columns with a projection instead of loading full entities.
- Return only selectable records, such as active ones, when the entity has such a state.
- Sort by a fixed, deterministic order, usually the display name and then `id`.
- Use a separate endpoint, such as `GET /api/departments/options`. Do not add an "all records" switch to the paginated search.
- If the table can grow large, accept a `keyword` and cap the result with a fixed limit instead of returning every row.

Do not skip pagination for data that grows with usage, such as histories, transactions, and logs.

## Performance Rules

- Avoid N+1 queries.
- Do not fetch unnecessary relationships.
- Separate filtering requirements from fetching requirements.
- Use appropriate projections, entity graphs, batch fetching, or dedicated queries when necessary.
- Avoid collection fetch joins in paginated queries unless pagination correctness is explicitly handled.
- Review indexes for frequently filtered and sorted fields.
- Evaluate generated SQL for complex queries.
- Do not assume that EXISTS is always faster than JOIN.

## Shared Query Infrastructure

- Reuse shared query utilities across JPA modules.
- Inspect the existing utilities before introducing new query infrastructure:

| Utility | Location |
|---|---|
| `SpecBuilder`, `Specs` | `common-jpa`, package `com.example.common.jpa.specification` |
| `PageResponse` | `common-web`, package `com.example.common.web.dto` |
| `PageableSupport` | Each module, package `com.example.{module}.common.page` |

- Keep shared query utilities independent of business entities.
- Keep entity-specific Specifications inside their owning modules.
- Do not create dependencies between unrelated business modules merely to reuse query utilities.
- Do not move existing utilities between modules without approval.

## Exceptions

Specifications are the default approach for dynamic entity searches, not a mandatory solution for every database operation.

Alternative approaches may be used for:

- Complex reporting queries.
- Aggregation and GROUP BY queries.
- Bulk updates and deletes.
- Complex DTO projections.
- Performance-critical queries.
- Database-specific operations.

Explain the reason when deviating from the standard query pattern.

## Verification

Before completing a query-related task:

- Verify optional filters.
- Verify combined filter conditions.
- Verify empty search requests.
- Verify keyword searches.
- Verify range boundaries.
- Verify pagination and sorting.
- Verify count-query correctness.
- Check for N+1 queries when mapping related data.
- Compile and test the affected modules.