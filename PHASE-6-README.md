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
