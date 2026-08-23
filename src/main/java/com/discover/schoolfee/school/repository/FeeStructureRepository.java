package com.discover.schoolfee.school.repository;

import com.discover.schoolfee.school.domain.FeeStructure;
import com.discover.schoolfee.school.dto.SchoolListResponses.FeeStructureListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {

    @Query("""
            select new com.discover.schoolfee.school.dto.SchoolListResponses$FeeStructureListResponse(
                s.id, s.code, s.name, s.description,
                (select max(v2.versionNumber) from FeeStructureVersion v2 where v2.feeStructure = s),
                s.modifiedAt
            )
            from FeeStructure s
            where (:search is null or :search = '' or
                   lower(s.code) like lower(concat('%', :search, '%')) or
                   lower(s.name) like lower(concat('%', :search, '%')))
            order by s.modifiedAt desc, s.id desc
            """)
    Page<FeeStructureListResponse> search(String search, Pageable pageable);

    Optional<FeeStructure> findByCode(String code);
}
