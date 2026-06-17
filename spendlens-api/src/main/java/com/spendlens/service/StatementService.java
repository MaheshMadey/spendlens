package com.spendlens.service;

import com.spendlens.domain.Statement;
import com.spendlens.exception.AccessDeniedException;
import com.spendlens.exception.ResourceNotFoundException;
import com.spendlens.repository.ImportJobRepository;
import com.spendlens.repository.StatementRepository;
import com.spendlens.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.UUID;

@Service
public class StatementService {

    private final StatementRepository statementRepository;
    private final TransactionRepository transactionRepository;
    private final ImportJobRepository importJobRepository;
    private final S3Service s3Service;

    public StatementService(StatementRepository statementRepository,
                            TransactionRepository transactionRepository,
                            ImportJobRepository importJobRepository,
                            S3Service s3Service) {
        this.statementRepository = statementRepository;
        this.transactionRepository = transactionRepository;
        this.importJobRepository = importJobRepository;
        this.s3Service = s3Service;
    }

    @Transactional
    public void deleteStatement(UUID statementId, UUID userId) {
        Statement statement = statementRepository.findByIdWithUser(statementId)
                .orElseThrow(() -> new ResourceNotFoundException("Statement not found"));
        if (!statement.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
        transactionRepository.deleteByStatementId(statementId);
        importJobRepository.deleteByStatementId(statementId);
        try {
            s3Service.delete(statement.getS3Key());
        } catch (IOException e) {
            // file already gone; continue with DB delete
        }
        statementRepository.deleteById(statementId);
    }
}
