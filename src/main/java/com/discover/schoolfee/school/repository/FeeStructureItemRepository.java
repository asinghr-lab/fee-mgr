package com.discover.schoolfee.school.repository;

import com.discover.schoolfee.school.domain.FeeStructureItem;
import com.discover.schoolfee.school.dto.SchoolListResponses.FeeItemListResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface FeeStructureItemRepository extends JpaRepository<FeeStructureItem, Long> {

    @Query("""
            select new com.discover.schoolfee.school.dto.SchoolListResponses$FeeItemListResponse(
                i.id, v.id, c.id, c.code, c.name, i.amount, i.frequency, i.displayOrder
            )
            from FeeStructureItem i
            join i.feeStructureVersion v
            join i.feeComponent c
            where v.id in :versionIds
            order by v.versionNumber desc, i.displayOrder asc, i.id asc
            """)
    List<FeeItemListResponse> findItemResponsesForVersions(List<Long> versionIds);

    List<FeeStructureItem> findByFeeStructureVersionIdOrderByDisplayOrderAscIdAsc(Long versionId);
}
