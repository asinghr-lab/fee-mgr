package com.discover.schoolfee.billing.repository;

import com.discover.schoolfee.billing.domain.CancellationRequest;
import com.discover.schoolfee.billing.domain.CancellationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CancellationRequestRepository
        extends JpaRepository<CancellationRequest, Long> {

    Optional<CancellationRequest> findTopByInvoiceIdOrderByRequestNumberDesc(
            Long invoiceId);

    Optional<CancellationRequest> findByInvoiceIdAndStatus(
            Long invoiceId,
            CancellationStatus status);

    boolean existsByInvoiceIdAndStatus(
            Long invoiceId,
            CancellationStatus status);

    List<CancellationRequest> findByInvoiceIdOrderByRequestNumberDesc(
            Long invoiceId);
}