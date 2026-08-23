# School Fee Management - Phase 3 (Regenerated)

Phase 3 is a cumulative, runnable baseline built from the approved Phase 2 baseline:
`fee-mgr-phase-2-thymeleaf-fixed.zip`.

This regeneration incorporates the frozen module/package/DTO architecture and the approved data-access rules.

## Phase 3 scope

Phase 3 implements the finalized School and Fee Configuration design:

- `FeeComponent` does not store frequency.
- `FeeComponent` code and name are immutable after creation.
- If a component needs a new code/name, create a new component.
- Fee component description and active state may be changed.
- Inactive components are not available when creating a fee-structure version.
- `FeeStructure` is a master definition identified by a unique code.
- `FeeStructureVersion` is immutable and stores a snapshot of the structure name.
- Any fee-structure change other than description creates a new version.
- A version may contain any number of components.
- Frequency is stored on `FeeStructureItem`.
- Amount is stored on `FeeStructureItem`.
- Grade has a user-editable `section`, defaulting to `A`.
- A Grade links to one `FeeStructureVersion` at a time.
- Only ADMIN can change the Grade -> FeeStructureVersion link.
- Re-linking a grade requires UI confirmation.
- Thymeleaf MVC URLs use `/ui/...`.
- REST APIs use `/api/...`.
- DTOs are used at the web/API boundary.

## Data-access architecture

The following rules are now mandatory throughout the application:

1. List pages use DTO projections rather than loading entity graphs.
2. Potentially large lists are paginated.
3. Default page size is 10.
4. List ordering is `modifiedAt DESC, id DESC` so recently created/modified records appear first.
5. UI pagination uses simple Previous/Next navigation.
6. Search is performed in the database using indexed/business identifiers where applicable.
7. Student lists support Admission Number search.
8. Fee structure lists support code/name search.
9. Fee component lists support code/name search.
10. Grade lists support code/name search.
11. Academic year lists support code/name search.
12. Enrollment lists support Admission Number search.
13. Detail pages use focused repository queries and DTO assembly.
14. No repository query should fetch-join multiple to-many collections.
15. Complex `@EntityGraph` usage is avoided.
16. JPA entities are not exposed directly to Thymeleaf views or REST responses.
17. `@ManyToOne` relationships are lazy by default.
18. Large `@OneToMany List` graphs are not used as the read model.
19. `FeeStructure` no longer exposes a versions collection for read operations.
20. `FeeStructureVersion` no longer exposes an items collection for read operations.

This avoids the Hibernate `MultipleBagFetchException` pattern encountered previously.

## Important fee-structure behavior

A fee structure is identified by a stable code.

Example:

```text
STANDARD
  v1 -> Tuition 5000 Monthly
  v2 -> Tuition 5500 Monthly + Transport 1000 Monthly
  v3 -> Tuition 5500 Monthly + Transport 1200 Monthly
```

Versions are immutable.

The structure master description can be changed without creating a new version. Changes to name, components, amount or frequency create a new version.

Each generated invoice in later phases will store the exact `FeeStructureVersion` used during invoice generation.

## Main Phase 3 pages

- `/ui/school/academic-years`
- `/ui/school/grades`
- `/ui/school/fee-components`
- `/ui/school/fee-structures`
- `/ui/school/fee-structures/{id}`
- `/ui/school/grade-fee-structures`
- `/ui/school/students`
- `/ui/school/students/new`
- `/ui/school/enrollments`

## REST APIs

### Paginated list APIs

```text
GET /api/school/academic-years?page=0&search=2026
GET /api/school/grades?page=0&search=G1
GET /api/school/fee-components?page=0&search=tuition
GET /api/school/fee-structures?page=0&search=standard
GET /api/school/students?page=0&search=ADM-1001
GET /api/school/enrollments?page=0&search=ADM-1001
```

Each returns a `PageResponse<T>` containing:

- `content`
- `page`
- `size`
- `totalElements`
- `totalPages`
- `first`
- `last`
- `hasPrevious`
- `hasNext`

### Fee structure APIs

```text
GET  /api/school/fee-structures/{id}
POST /api/school/fee-structures
POST /api/school/fee-structures/{id}/versions
PATCH /api/school/fee-structures/{id}/description
```

### Grade fee structure link

```text
POST /api/school/grades/{id}/fee-structure
```

ADMIN only.

## Development users

- `admin / admin123`
- `staff / staff123`

These credentials are development-only seed data.

## Run locally

```bash
./mvnw clean test
./mvnw spring-boot:run
```

Open:

```text
http://localhost:8080/login
```

## Verification checklist

Before accepting Phase 3 as the immutable baseline, verify:

1. `mvn clean test` passes.
2. Login works for ADMIN and STAFF.
3. Fee components can be created by ADMIN and STAFF.
4. Fee component code/name cannot be renamed.
5. Inactive components are excluded from fee-structure forms.
6. A fee structure can contain more than three components.
7. A new financial/configuration version leaves the previous version unchanged.
8. Structure name changes create a new version.
9. Description-only changes do not create a new version.
10. Grade -> FeeStructureVersion linking is ADMIN-only.
11. Re-linking a grade requires confirmation in the UI.
12. List screens show at most 10 records.
13. List screens sort by `modifiedAt DESC, id DESC`.
14. Previous/Next pagination preserves search criteria.
15. Student list supports Admission Number search.
16. Fee structure list supports code/name search.
17. REST list endpoints return paginated DTO responses.
18. Fee structure details load versions and items using focused queries.
19. No multiple-collection fetch graph is used.
20. `spring.jpa.open-in-view=false` remains enabled.
21. No Thymeleaf page receives a JPA collection graph for list rendering.
22. Existing Phase 2 Identity/security tests continue to pass.
