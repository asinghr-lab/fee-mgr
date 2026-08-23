package com.discover.schoolfee.billing.repository;
import com.discover.schoolfee.billing.domain.DiscountRequestItem; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface DiscountRequestItemRepository extends JpaRepository<DiscountRequestItem,Long>{ List<DiscountRequestItem> findByRequestIdOrderByIdAsc(Long requestId); }
