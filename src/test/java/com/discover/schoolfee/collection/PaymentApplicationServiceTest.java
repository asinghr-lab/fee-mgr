package com.discover.schoolfee.collection;

import com.discover.schoolfee.billing.repository.InvoiceRepository;
import com.discover.schoolfee.collection.application.PaymentApplicationService;
import com.discover.schoolfee.collection.domain.PaymentMethod;
import com.discover.schoolfee.collection.dto.CollectionRequests;
import com.discover.schoolfee.collection.repository.*;
import com.discover.schoolfee.school.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class PaymentApplicationServiceTest {
    @Mock PaymentRepository payments;
    @Mock PaymentAllocationRepository allocations;
    @Mock ReceiptSequenceRepository sequences;
    @Mock InvoiceRepository invoices;
    @Mock StudentRepository students;
    @Mock CollectionLedgerRepository ledgerQueries;

    @Test void allocationAmountMustBePositive(){
        PaymentApplicationService service = new PaymentApplicationService(payments,allocations,sequences,invoices,students,ledgerQueries);
        assertThrows(RuntimeException.class, () -> service.createPayment(
            new CollectionRequests.PaymentCreateRequest("ADM-1",new BigDecimal("100"),LocalDate.now(),PaymentMethod.CASH,null,null,
                List.of(new CollectionRequests.PaymentAllocationRequest(1L,BigDecimal.ZERO)) )));
    }
}
