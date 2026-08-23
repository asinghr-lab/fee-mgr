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
