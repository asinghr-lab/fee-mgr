package com.discover.schoolfee.school.repository;

import com.discover.schoolfee.school.domain.Grade;
import com.discover.schoolfee.school.dto.SchoolListResponses.GradeListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface GradeRepository extends JpaRepository<Grade, Long> {
    Optional<Grade> findByCode(String code);

    @Query("""
            select new com.discover.schoolfee.school.dto.SchoolListResponses$GradeListResponse(
                g.id, g.code, g.name, g.displayOrder, g.section, g.active,
                v.id, fs.code, v.name, v.versionNumber, g.modifiedAt
            )
            from Grade g
            left join g.feeStructureVersion v
            left join v.feeStructure fs
            where (:search is null or :search = '' or
                   lower(g.code) like lower(concat('%', :search, '%')) or
                   lower(g.name) like lower(concat('%', :search, '%')))
            order by g.modifiedAt desc, g.id desc
            """)
    Page<GradeListResponse> search(String search, Pageable pageable);
}
