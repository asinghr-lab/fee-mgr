package com.discover.schoolfee.collection.repository;

import com.discover.schoolfee.collection.domain.ReceiptSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ReceiptSequenceRepository extends JpaRepository<ReceiptSequence,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ReceiptSequence r where r.year=:year and r.month=:month")
    Optional<ReceiptSequence> findForUpdate(@Param("year") Integer year,@Param("month") Integer month);
}
