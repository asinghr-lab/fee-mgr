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
