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

## Monthly Reports Enhancement

The Phase 6 baseline has been extended with Billing > Monthly Reports:

- Grade-wise monthly collection summary.
- Student-level grade collection drill-down.
- Academic Year and billing-month selectors.
- Monthly Due based on non-cancelled ISSUED invoice net amounts for the selected billing month.
- Collected based on allocations to those invoices.
- Outstanding = Monthly Due - Collected, never below zero.
- Allocation Pending based on currently unallocated payments for students in the grade.
- Cancelled invoices are ignored.
- Student-level First/Previous/Next timestamp-based pagination.
- DTO-based Web and REST endpoints.
- No fetch graphs and no multiple-bag fetching.

## Monthly Reports Enhancement

The Phase 6 baseline has been extended with Billing > Monthly Reports:

- Grade-wise monthly collection summary.
- Student-level grade collection drill-down.
- Academic Year and billing-month selectors.
- Monthly Due based on non-cancelled ISSUED invoice net amounts for the selected billing month.
- Collected based on allocations to those invoices.
- Outstanding = Monthly Due - Collected, never below zero.
- Allocation Pending based on currently unallocated payments for students in the grade.
- Cancelled invoices are ignored.
- Student-level First/Previous/Next timestamp-based pagination.
- DTO-based Web and REST endpoints.
- No fetch graphs and no multiple-bag fetching.
