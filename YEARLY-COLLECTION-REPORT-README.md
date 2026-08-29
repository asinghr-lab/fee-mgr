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
