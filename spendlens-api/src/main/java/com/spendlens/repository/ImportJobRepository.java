package com.spendlens.repository;

import com.spendlens.domain.ImportJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImportJobRepository extends JpaRepository<ImportJob, UUID> {

    @Query("SELECT j FROM ImportJob j JOIN FETCH j.statement s JOIN FETCH s.user WHERE j.id = :id")
    Optional<ImportJob> findByIdWithDetails(@Param("id") UUID id);

    @Query("SELECT j FROM ImportJob j JOIN FETCH j.statement s JOIN FETCH s.user WHERE s.id = :statementId")
    List<ImportJob> findByStatementId(@Param("statementId") UUID statementId);

    @org.springframework.data.jpa.repository.Modifying
    @Query("DELETE FROM ImportJob j WHERE j.statement.id = :statementId")
    void deleteByStatementId(@Param("statementId") UUID statementId);
}
