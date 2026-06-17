package com.spendlens.repository;

import com.spendlens.domain.Statement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StatementRepository extends JpaRepository<Statement, UUID> {
    List<Statement> findByUserIdOrderByUploadedAtDesc(UUID userId);

    @Query("SELECT s FROM Statement s JOIN FETCH s.user WHERE s.id = :id")
    Optional<Statement> findByIdWithUser(@Param("id") UUID id);
}
