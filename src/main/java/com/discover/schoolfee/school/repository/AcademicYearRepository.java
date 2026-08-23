package com.discover.schoolfee.school.repository;

import com.discover.schoolfee.school.domain.AcademicYear;
import com.discover.schoolfee.school.dto.SchoolListResponses.AcademicYearListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {
    Optional<AcademicYear> findByCode(String code);

    @Query("""
            select new com.discover.schoolfee.school.dto.SchoolListResponses$AcademicYearListResponse(
                y.id, y.code, y.name, y.startDate, y.endDate, y.active, y.modifiedAt
            )
            from AcademicYear y
            where (:search is null or :search = '' or
                   lower(y.code) like lower(concat('%', :search, '%')) or
                   lower(y.name) like lower(concat('%', :search, '%')))
            order by y.modifiedAt desc, y.id desc
            """)
    Page<AcademicYearListResponse> search(String search, Pageable pageable);
}
