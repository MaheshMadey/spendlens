package com.spendlens.repository;

import com.spendlens.domain.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Page<Transaction> findByUserIdAndTxDateBetween(
        UUID userId, LocalDate start, LocalDate end, Pageable pageable);

    List<Transaction> findByUserIdAndTxDateBetween(UUID userId, LocalDate start, LocalDate end);

    boolean existsByUserIdAndTxDateAndAmountAndMerchantNormalized(
        UUID userId, LocalDate txDate, java.math.BigDecimal amount, String merchantNormalized);

    List<Transaction> findByUserId(UUID userId);

    @Query("SELECT MAX(t.txDate) FROM Transaction t WHERE t.user.id = :userId")
    Optional<LocalDate> findLatestTxDateByUserId(UUID userId);

    @org.springframework.data.jpa.repository.Modifying
    @Query("DELETE FROM Transaction t WHERE t.statement.id = :statementId")
    void deleteByStatementId(@Param("statementId") UUID statementId);

    @Query("""
        SELECT t FROM Transaction t
        WHERE t.user.id = :userId
        AND t.merchantNormalized = :merchant
        ORDER BY t.txDate DESC
        """)
    List<Transaction> findByUserIdAndMerchantNormalizedOrderByTxDateDesc(
        UUID userId, String merchant);
}
