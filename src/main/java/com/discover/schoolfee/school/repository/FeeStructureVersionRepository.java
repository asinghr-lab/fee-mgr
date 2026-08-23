package com.discover.schoolfee.school.repository;

import com.discover.schoolfee.school.domain.FeeStructureVersion;
import com.discover.schoolfee.school.dto.SchoolListResponses.FeeStructureVersionListResponse;
import com.discover.schoolfee.school.dto.SchoolListResponses.FeeStructureVersionOption;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FeeStructureVersionRepository extends JpaRepository<FeeStructureVersion, Long> {

    @Query("""
            select new com.discover.schoolfee.school.dto.SchoolListResponses$FeeStructureVersionListResponse(
                v.id, s.id, s.code, v.name, v.versionNumber,
                v.createdAt, v.createdBy, v.modifiedAt
            )
            from FeeStructureVersion v
            join v.feeStructure s
            where s.id = :feeStructureId
            order by v.versionNumber desc
            """)
    List<FeeStructureVersionListResponse> findVersionResponses(Long feeStructureId);

    @Query("""
            select new com.discover.schoolfee.school.dto.SchoolListResponses$FeeStructureVersionOption(
                v.id, s.id, s.code, v.name, v.versionNumber
            )
            from FeeStructureVersion v
            join v.feeStructure s
            order by s.code asc, v.versionNumber desc
            """)
    List<FeeStructureVersionOption> findAllOptions();

    @Query("select v from FeeStructureVersion v where v.feeStructure.id = :feeStructureId order by v.versionNumber desc")
    List<FeeStructureVersion> findByFeeStructureIdOrderByVersionNumberDesc(Long feeStructureId);

    Optional<FeeStructureVersion> findTopByFeeStructureIdOrderByVersionNumberDesc(Long feeStructureId);
}
