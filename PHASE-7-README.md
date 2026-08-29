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
