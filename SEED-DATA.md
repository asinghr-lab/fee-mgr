# Phase 5 seed data

`SchoolDataInitializer` initializes the following demo data.

## Academic year
- 2026-27

## Grades
- Grade1 through Grade12
- Section A

## Students
- 3 students per grade
- 36 students total
- Admission numbers: `ADM-G01-001` ... `ADM-G12-003`

## Fee components

| Component | Frequency | Amount |
|---|---|---:|
| Admission Fee | One-Time | 10,000 |
| Annual Fee | Annual | 12,000 |
| Development Fee | Half-Yearly | 5,000 |
| Building Fee | Half-Yearly | 4,000 |
| Trip Fee | Quarterly | 1,500 |
| Library Fee | Quarterly | 300 |
| Tuition Fee | Monthly | 3,000 |
| Computer Fee | Monthly | 200 |
| Transport Fee | Monthly | 1,000 |

## Fee structure

`STANDARD` version 1 contains all nine components above.

Every Grade1-Grade12 grade is linked to `STANDARD` version 1.

The initializer is idempotent for grades, fee components, students and enrollments. It does not modify an existing fee-structure version because fee-structure versions are immutable.
