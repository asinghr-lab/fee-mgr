package com.discover.schoolfee.billing.repository;

import com.discover.schoolfee.billing.domain.InvoiceSequence;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface InvoiceSequenceRepository extends JpaRepository<InvoiceSequence, Integer> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select s from InvoiceSequence s where s.year=:year")
	Optional<InvoiceSequence> findForUpdate(@Param("year") Integer year);
}
