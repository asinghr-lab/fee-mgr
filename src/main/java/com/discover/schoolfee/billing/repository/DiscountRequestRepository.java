package com.discover.schoolfee.billing.repository;
import com.discover.schoolfee.billing.domain.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface DiscountRequestRepository extends JpaRepository<DiscountRequest,Long>{ Optional<DiscountRequest> findByInvoiceId(Long invoiceId); boolean existsByInvoiceId(Long invoiceId); }
