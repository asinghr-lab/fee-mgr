package com.discover.schoolfee.school.repository;

import com.discover.schoolfee.school.domain.FeeComponent;
import com.discover.schoolfee.school.dto.SchoolListResponses.FeeComponentListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FeeComponentRepository extends JpaRepository<FeeComponent, Long> {
    Optional<FeeComponent> findByCode(String code);

    @Query("""
            select new com.discover.schoolfee.school.dto.SchoolListResponses$FeeComponentListResponse(
                c.id, c.code, c.name, c.description, c.active, c.modifiedAt
            )
            from FeeComponent c
            where (:search is null or :search = '' or
                   lower(c.code) like lower(concat('%', :search, '%')) or
                   lower(c.name) like lower(concat('%', :search, '%')))
            order by c.modifiedAt desc, c.id desc
            """)
    Page<FeeComponentListResponse> search(String search, Pageable pageable);

    List<FeeComponent> findByActiveTrueOrderByNameAsc();
}
