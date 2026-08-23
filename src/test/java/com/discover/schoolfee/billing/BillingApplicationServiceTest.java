package com.discover.schoolfee.billing;

import com.discover.schoolfee.billing.application.BillingApplicationService;
import com.discover.schoolfee.billing.dto.BillingRequests;
import com.discover.schoolfee.billing.repository.*;
import com.discover.schoolfee.school.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class BillingApplicationServiceTest {
    @Mock InvoiceRepository invoices;
    @Mock InvoiceItemRepository items;
    @Mock InvoiceSequenceRepository sequences;
    @Mock DiscountRequestRepository discounts;
    @Mock DiscountRequestItemRepository discountItems;
    @Mock CancellationRequestRepository cancellations;
    @Mock StudentRepository students;
    @Mock StudentEnrollmentRepository enrollments;
    @Mock AcademicYearRepository years;
    @Mock GradeRepository grades;
    @Mock FeeStructureItemRepository structureItems;

    @Test
    void invalidMonthlyPeriodIsRejectedBeforeStudentLookup() {
        BillingApplicationService service = service();
        assertThrows(IllegalArgumentException.class, () -> service.generate(
                new BillingRequests.GenerateInvoiceRequest(
                        com.discover.schoolfee.school.domain.FeeFrequency.MONTHLY,
                        2026, 13, null, null, null, null)));
    }

    @Test
    void oneTimeGenerationRejectsPeriodSelectors() {
        BillingApplicationService service = service();
        assertThrows(IllegalArgumentException.class, () -> service.generate(
                new BillingRequests.GenerateInvoiceRequest(
                        com.discover.schoolfee.school.domain.FeeFrequency.ONE_TIME,
                        2026, 8, null, null, null, null)));
    }

    private BillingApplicationService service() {
        return new BillingApplicationService(
                invoices, items, sequences, discounts, discountItems, cancellations,
                students, enrollments, years, grades, structureItems);
    }
}
