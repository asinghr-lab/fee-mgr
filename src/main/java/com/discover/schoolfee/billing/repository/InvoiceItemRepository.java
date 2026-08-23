package com.discover.schoolfee.billing.repository;
import com.discover.schoolfee.billing.domain.InvoiceItem; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface InvoiceItemRepository extends JpaRepository<InvoiceItem,Long>{ List<InvoiceItem> findByInvoiceIdOrderByDisplayOrderAscIdAsc(Long invoiceId); }
