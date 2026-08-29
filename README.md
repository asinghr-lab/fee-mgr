# School Fee Management - Phase 2

## Baseline
Phase 2 is built directly from `fee-mgr-v2-thymeleaf-layout-dialect-sidebar-fixed.zip` (Phase 1).

## Scope
The School module is introduced as a modular bounded context and exposes REST APIs plus Thymeleaf UI.

### School module
- AcademicYear
- Grade
- Student
- StudentEnrollment
- FeeComponent
- FeeStructure
- FeeStructureItem

Fee configuration is intentionally part of the School module, per the agreed design.

## Security
School UI and REST APIs require `ADMIN` or `STAFF`.

Seed users:
- `admin` / `admin123`
- `staff` / `staff123`

## UI
- `/school/academic-years`
- `/school/grades`
- `/school/students`
- `/school/students/new`
- `/school/enrollments`
- `/school/fee-components`
- `/school/fee-structures`

All authenticated pages use Thymeleaf Layout Dialect via `layout:decorate="~{fragments/layout}"`.

## REST API
Base URL: `/api/school`

### Academic Years
- `GET /academic-years`
- `POST /academic-years`
- `PUT /academic-years/{id}`

POST/PUT example:
```json
{
  "code": "2026-27",
  "name": "Academic Year 2026-27",
  "startDate": "2026-04-01",
  "endDate": "2027-03-31",
  "active": true
}
```

### Grades
- `GET /grades`
- `POST /grades`
- `PUT /grades/{id}`

```json
{
  "code": "G1",
  "name": "Grade 1",
  "displayOrder": 4,
  "active": true
}
```

### Fee Components
- `GET /fee-components`
- `POST /fee-components`
- `PUT /fee-components/{id}`

```json
{
  "code": "TUITION",
  "name": "Tuition Fee",
  "frequency": "MONTHLY",
  "active": true
}
```

Supported frequencies: `MONTHLY`, `QUARTERLY`, `HALF_YEARLY`, `ANNUAL`, `ONE_TIME`.

### Fee Structures
- `GET /fee-structures`
- `GET /fee-structures/{id}`
- `POST /fee-structures`
- `PUT /fee-structures/{id}`

```json
{
  "academicYearId": 1,
  "gradeId": 4,
  "name": "Grade 1 Standard Fee Structure",
  "active": true,
  "items": [
    {
      "componentId": 1,
      "amount": 2500.00,
      "discountAllowed": true
    },
    {
      "componentId": 2,
      "amount": 1000.00,
      "discountAllowed": false
    }
  ]
}
```

A grade can have only one fee structure for an academic year.

### Students
- `GET /students`
- `POST /students`
- `PUT /students/{id}`

```json
{
  "admissionNumber": "ADM-1001",
  "firstName": "Aarav",
  "lastName": "Rawat",
  "fatherName": "Rajesh Rawat",
  "motherName": "Sunita Rawat",
  "dateOfBirth": "2017-06-15",
  "gender": "MALE",
  "mobileNumber": "9876543210",
  "addressLine1": "Main Road",
  "addressLine2": "Near School",
  "city": "Kotdwar",
  "state": "Uttarakhand"
}
```

### Student Enrollment
- `GET /enrollments`
- `POST /enrollments`
- `POST /enrollments/{id}/withdraw`

```json
{
  "studentId": 1,
  "academicYearId": 1,
  "gradeId": 4,
  "enrollmentDate": "2026-04-01"
}
```

A student can have only one enrollment per academic year.

## Test suites
The phase contains:
- `SchoolApplicationServiceTest`
- `SchoolRestControllerSecurityTest`
- Existing Phase-1 Identity test suites

Tests cover duplicate constraints, fee structure creation, enrollment constraints and role-based access to School APIs.

## Running locally
```bash
./mvnw clean test
./mvnw spring-boot:run
```

Open `http://localhost:8080/login`.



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


# School Fee Management - Phase 4 (Billing)

Phase 4 is a cumulative runnable baseline built **only** from the supplied `fee-mgr-phase3-baseline.zip`.
The supplied Phase 3 baseline is the source of truth; previous generated Phase 3 artifacts are not used.

## Phase 4 scope

Billing is introduced as a separate module using the frozen package architecture:

```text
billing/
├── domain/
├── repository/
├── application/
├── dto/
├── web/
└── api/
```

Implemented:

- Invoice and InvoiceItem.
- Invoice status is `ISSUED` or `CANCELLED`; no DRAFT status.
- Every generated invoice stores the exact FeeStructureVersion used for generation and immutable fee-structure snapshots.
- Invoice number format is `INV-YYYY-NNNNNN`.
- The sequence is common to all invoice frequencies and is reset by calendar year using a database-backed sequence table with row locking.
- Generation date is stored separately on Invoice.
- Manual invoice generation for Monthly, Quarterly, Half-yearly, Annual and One-time frequencies.
- Generation UI keeps each frequency in its own section so the period selector is mutually exclusive and unambiguous.
- Monthly billing month is selected by month name in the UI and stored internally as month number.
- Quarterly billing quarter is Q1-Q4.
- Half-yearly billing half is H1/H2.
- Annual uses the billing year.
- One-time uses no month/quarter/half selector.
- Generation can target all eligible students, one grade, or one student by admission number.
- Students must have an active enrollment and an active grade with a FeeStructureVersion linked.
- An existing ISSUED invoice for the same student, academic year, frequency and billing period is skipped.
- One-time generation is skipped when the student already has an ISSUED one-time invoice for the academic year.
- Generation produces a summary showing generated and skipped students and the reason for every skip.
- Invoice list uses DTO projection, page size 10 and `modifiedAt DESC, id DESC` ordering.
- Invoice list supports invoice number / admission number search and status filtering.
- Invoice detail uses focused queries for invoice items and request information; no multi-bag fetch graph is used.
- Staff can submit one DiscountRequest for an ISSUED invoice, containing one or more invoice items.
- A DiscountRequest records requested discount amount per selected invoice item.
- No second DiscountRequest can be created for the same invoice.
- DiscountRequest and CancellationRequest are mutually exclusive while one is pending.
- Admin decides each requested discount item by approve/reject only; no amount override is provided.
- Final DiscountRequest status is APPROVED, PARTIALLY_APPROVED or REJECTED; PENDING is used while awaiting Admin decision.
- Approved discount cannot exceed the requested amount.
- Approved discounts update Invoice and InvoiceItem discount/net amounts while the invoice remains ISSUED.
- Staff can submit a CancellationRequest for an ISSUED invoice.
- Only ADMIN can approve/reject cancellation.
- Approved cancellation changes the invoice to CANCELLED.
- Invoice details show discount/cancellation request audit fields: createdBy/createdAt and approvedBy/approvedAt.
- An ISSUED replacement invoice can be linked to an unlinked CANCELLED invoice belonging to the same student.

## Collection boundary

Payment and PaymentAllocation are intentionally not introduced in Phase 4. The Collection module will own payment allocation and the rules that depend on whether an invoice is partially or fully paid. In particular, the agreed rule that discount/cancellation requests are blocked for partially paid invoices will be enforced when Collection is added, without duplicating payment state inside Billing.

## Data-access rules

1. List pages use DTO projections.
2. Potentially large lists are paginated with default size 10.
3. UI pagination is Previous/Next only.
4. Ordering is `modifiedAt DESC, id DESC`.
5. Search happens in the database using business identifiers.
6. Detail pages use focused repository queries and DTO assembly.
7. No repository query fetch-joins multiple to-many collections.
8. Complex `@EntityGraph` use is avoided.
9. JPA entities are not exposed by web/API controllers.
10. To-one relationships are LAZY.
11. Large to-many graphs are not used as the read model.

## Main Phase 4 pages

```text
/ui/billing/invoices
/ui/billing/invoice-generation
/ui/billing/invoices/{id}
```

## REST APIs

```text
GET  /api/billing/invoices
GET  /api/billing/invoices/{id}
POST /api/billing/invoices/generate
POST /api/billing/invoices/{id}/discount-requests
POST /api/billing/discount-requests/{id}/decision
POST /api/billing/invoices/{id}/cancellation-requests
POST /api/billing/cancellation-requests/{id}/decision
POST /api/billing/invoices/{id}/replacement-link
```

## Verification checklist

1. Phase 3 tests remain green.
2. Invoice generation creates ISSUED invoices.
3. Invoice number uses `INV-YYYY-NNNNNN` and a common yearly sequence.
4. Sequence increments across all invoice frequencies.
5. Sequence restarts for a new calendar year.
6. Monthly, quarterly, half-yearly, annual and one-time selectors are mutually exclusive in the UI.
7. Existing ISSUED invoice causes generation to be skipped for the same billing period.
8. Generation summary identifies skipped students.
9. Generated invoice stores the exact fee structure version used.
10. Invoice items snapshot component code/name, amount and frequency.
11. Invoice list is paginated and sorted by modified time descending.
12. Invoice detail does not use a multi-collection fetch graph.
13. Staff can create a discount request with one or more invoice items.
14. Duplicate discount request is blocked.
15. Admin can approve/reject each requested component without overriding the amount.
16. Final discount status is correctly calculated as APPROVED, PARTIALLY_APPROVED or REJECTED.
17. Approved discount updates invoice totals and leaves invoice ISSUED.
18. Staff can request cancellation; only Admin can decide it.
19. Approved cancellation changes invoice to CANCELLED.
20. Request audit fields are visible on invoice detail.
21. Replacement linking requires ISSUED replacement invoice + CANCELLED source invoice for the same student.
22. Previously linked cancelled invoices are not offered again.




# School Fee Management - Phase 5 (Collection)

Phase 5 is a cumulative baseline built exclusively on the supplied `fee-mgr-phase4-baseline.zip`.

## Scope

- Introduces the `collection` module with `domain`, `repository`, `application`, `dto`, `web`, and `api` packages.
- Payment and PaymentAllocation are owned by Collection.
- No refunds or payment reversals are implemented.
- Payment can be collected without an invoice and remains unallocated until allocation is performed.
- A payment may be allocated to one or more eligible ISSUED invoices belonging to the same student.
- Allocation cannot exceed the payment's unallocated amount or an invoice's outstanding amount.
- Fully allocated invoices no longer appear as eligible payment targets.
- Receipt numbers use creation timestamp year/month and a database-backed monthly sequence: `REC-2026-AUG-000001`.
- Receipt number generation is independent of the payment date entered by staff.
- Student Ledger is introduced with invoice, payment, cancelled-invoice, summary and YTD component sections.
- Ledger sections show the latest 10 records and provide links to the full paginated list where applicable.
- Student list now supports grade filtering and has a View button opening the Student Ledger.
- Student Ledger provides Generate Invoice and Collect Payment actions.
- Ledger calculations follow the agreed rules:
  - ledger surplus = max(payments received - issued invoice net, 0)
  - ledger due = max(issued invoice net - payments received, 0)
  - allocation pending = max(payments received - allocated payments, 0)
- Billing now receives a read-only payment-status port implemented by Collection.
- Discount and cancellation requests are blocked once any payment allocation exists against an invoice. This covers the agreed partially-paid rule and also prevents requests against fully-paid invoices.
- Collection does not introduce a JPA collection graph or fetch graph.

## Data access

- Payment lists use DTO projections.
- Default list size is 10.
- Previous/Next pagination is used.
- Ordering is `modifiedAt DESC, id DESC`.
- Student ledger sections use focused DTO queries rather than entity graphs.
- No multiple to-many fetch join is introduced.

## UI

```text
/ui/collection/payments
/ui/collection/payments/{id}
/ui/collection/collect
/ui/collection/student-ledger/{admissionNumber}
```

## REST

```text
GET  /api/collection/payments
GET  /api/collection/payments/{id}
POST /api/collection/payments
POST /api/collection/payments/{id}/allocations
GET  /api/collection/student-ledger/{admissionNumber}
```

## Verification checklist

1. Phase 4 source remains the baseline.
2. Payment can be recorded for an active student without an invoice.
3. Receipt number uses creation year/month and six-digit monthly sequence.
4. One payment can be allocated to multiple invoices.
5. Allocation cannot exceed payment unallocated balance.
6. Allocation cannot exceed invoice outstanding amount.
7. Only ISSUED invoices of the same student can be allocated.
8. Fully allocated invoices are not eligible.
9. Student Ledger displays invoice/payment/cancelled-invoice sections and summary metrics.
10. Ledger uses the agreed surplus/due/allocation-pending formulas.
11. Student list supports grade filter and ledger View action.
12. Billing discount/cancellation workflows consult Collection's payment-status port.
13. No refund/reversal functionality is introduced.



# Phase 6 - Reporting & Dashboard

Built on the immutable Phase 5 baseline.

## Scope
- Dashboard
- Today's collection using `Payment.paymentDate`
- Current month's collection using `Payment.paymentDate`
- Academic-Year YTD collection using the selected Academic Year's actual dates
- Grade-wise metrics
- Current-month invoice generation summary using `Invoice.generationDate`
- Student-level Academic-Year YTD fee-component report
- Invoice/payment summaries
- Outstanding/due, ledger surplus and allocation-pending metrics
- Recent issued/cancelled invoice summaries
- Timestamp-based First/Previous/Next invoice pagination
- DTO-based web and REST reporting APIs
- Reporting queries use aggregate/projection access; no fetch graph or multiple-bag fetching

## REST endpoints
- `GET /api/reporting/academic-years`
- `GET /api/reporting/dashboard?academicYearId={id}`
- `GET /api/reporting/students/{studentId}/ytd?academicYearId={id}`
- `GET /api/reporting/invoices/recent?status=ISSUED&gradeId=&month=&search=&before=&after=`

## Web endpoints
- `/ui/dashboard`
- `/ui/reporting/dashboard`
- `/ui/reporting/student/{studentId}/ytd`
- `/ui/reporting/invoices`

Calendar-Year YTD reporting is intentionally not included. Academic-Year reporting is the only YTD report in Phase 6.

# Phase 7 — Yearly Grade Collection Report

Built on the Phase 6 Student Collection frequency-report baseline.

## Features
- Billing sidebar menu: **Yearly Report**
- Academic Year + Grade selectors
- Yearly Grade Collection Report
- Student-level totals by One-Time, Yearly, Half-Yearly, Quarterly and Monthly frequency
- Total Due, Collected and Outstanding
- Student links to the existing Student Collection Report
- Student Collection Report Back button returns to Yearly Report when entered from Yearly Report
- Timestamp/id cursor pagination
- DTO-based web and REST endpoints
- No fetch graphs and no multiple-bag fetching

## Attribution rules
- One-Time, Yearly, Half-Yearly and Quarterly invoices: generation date must fall within the selected academic year.
- Monthly invoices: billing month must fall within the selected academic year.
- Cancelled invoices are excluded.
- Collected: all payments received during the selected academic year, regardless of allocation.
- Outstanding: Total Due - Collected.


# Yearly Collection Report

Adds Billing -> Yearly Report as a grade-wise report for a selected Academic Year.

## UI
GET `/ui/billing/yearly-reports?academicYearId={id}`

## REST
GET `/api/billing/yearly-collection-reports?academicYearId={id}`

Grade links navigate to the existing Yearly Grade Collection Report at:
`/ui/billing/yearly-reports/grades/{gradeId}?academicYearId={id}`.

## Rules
- One-Time, Annual, Half-Yearly and Quarterly invoices use generation date within the academic year.
- Monthly invoices use billing year/month within the academic year.
- Cancelled invoices are excluded.
- Collected is all payments received during the academic year for students enrolled in the grade, regardless of allocation.
- Total-Due is the sum of all five frequency due columns.
- Outstanding = Total-Due - Collected; negative values are retained.
- School name comes from `school.name` in application.properties.
- No fetch graphs or multiple-bag fetching are used.