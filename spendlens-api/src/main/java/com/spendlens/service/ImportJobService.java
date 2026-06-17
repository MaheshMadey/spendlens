package com.spendlens.service;

import com.spendlens.domain.*;
import com.spendlens.exception.ResourceNotFoundException;
import com.spendlens.parser.ParseResult;
import com.spendlens.parser.ParsedTransaction;
import com.spendlens.parser.StatementParser;
import com.spendlens.parser.StatementParserFactory;
import com.spendlens.repository.*;
import com.spendlens.util.EncryptionUtils;
import com.spendlens.util.MerchantNormalizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ImportJobService {

    private static final Logger log = LoggerFactory.getLogger(ImportJobService.class);

    private final ImportJobRepository importJobRepository;
    private final StatementRepository statementRepository;
    private final TransactionRepository transactionRepository;
    private final StatementParserFactory parserFactory;
    private final S3Service s3Service;
    private final ClassificationService classificationService;
    private final EncryptionUtils encryption;
    private final MerchantNormalizer normalizer;
    private final SubscriptionDetectionService subscriptionDetection;

    public ImportJobService(ImportJobRepository importJobRepository,
                             StatementRepository statementRepository,
                             TransactionRepository transactionRepository,
                             StatementParserFactory parserFactory,
                             S3Service s3Service,
                             ClassificationService classificationService,
                             EncryptionUtils encryption,
                             MerchantNormalizer normalizer,
                             SubscriptionDetectionService subscriptionDetection) {
        this.importJobRepository = importJobRepository;
        this.statementRepository = statementRepository;
        this.transactionRepository = transactionRepository;
        this.parserFactory = parserFactory;
        this.s3Service = s3Service;
        this.classificationService = classificationService;
        this.encryption = encryption;
        this.normalizer = normalizer;
        this.subscriptionDetection = subscriptionDetection;
    }

    @Async("importExecutor")
    @Transactional
    public void processJob(UUID jobId) {
        ImportJob job = importJobRepository.findByIdWithDetails(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));

        try {
            job.setStatus(ImportJob.Status.PARSING);
            importJobRepository.save(job);

            Statement statement = job.getStatement();
            String filename = statement.getFilename();
            byte[] fileBytes = s3Service.download(statement.getS3Key()).readAllBytes();

            // Primary parser selection by filename
            StatementParser parser = parserFactory.getParser(filename, null);

            // Content-based fallback: if a non-GPay PDF parser is selected but the PDF
            // looks like a GPay statement, switch to the GPay parser
            if (!(parser instanceof com.spendlens.parser.GPayStatementParser)
                    && filename != null && filename.toLowerCase().endsWith(".pdf")) {
                String rawText = extractPdfText(fileBytes);
                if (parserFactory.getGPayParser().looksLikeGPay(rawText)) {
                    parser = parserFactory.getGPayParser();
                }
            }

            ParseResult result = parser.parse(new java.io.ByteArrayInputStream(fileBytes), filename);

            statement.setBankName(result.bankName());
            statement.setPeriodStart(result.periodStart());
            statement.setPeriodEnd(result.periodEnd());
            statementRepository.save(statement);

            job.setStatus(ImportJob.Status.CLASSIFYING);
            job.setTxTotal(result.transactions().size());
            importJobRepository.save(job);

            List<String> merchants = result.transactions().stream()
                    .map(t -> normalizer.normalize(t.description()))
                    .distinct()
                    .collect(Collectors.toList());

            UUID userId = statement.getUser().getId();
            Map<String, Category> categoryMap = classificationService.classifyBatch(userId, merchants);

            List<Transaction> toSave = new java.util.ArrayList<>();
            int skipped = 0;
            for (ParsedTransaction pt : result.transactions()) {
                String merchantNorm = normalizer.normalize(pt.description());
                boolean dup = transactionRepository.existsByUserIdAndTxDateAndAmountAndMerchantNormalized(
                        userId, pt.date(), pt.amount(), merchantNorm);
                if (dup) { skipped++; continue; }

                Transaction tx = new Transaction();
                tx.setStatement(statement);
                tx.setUser(statement.getUser());
                tx.setTxDate(pt.date());
                tx.setAmount(pt.amount());
                tx.setTxType(pt.txType());
                tx.setDescriptionEncrypted(encryption.encrypt(pt.description()));
                tx.setMerchantNormalized(merchantNorm);
                tx.setCategory(categoryMap.get(merchantNorm));
                toSave.add(tx);
            }
            transactionRepository.saveAll(toSave);
            int imported = toSave.size();

            job.setStatus(ImportJob.Status.COMPLETE);
            job.setTxImported(imported);
            job.setTxSkipped(skipped);
            importJobRepository.save(job);

            subscriptionDetection.detect(userId);

        } catch (Exception e) {
            log.error("Import job {} failed", jobId, e);
            job.setStatus(ImportJob.Status.FAILED);
            job.setErrorCode("IMPORT_FAILED");
            job.setErrorMessage(e.getMessage());
            importJobRepository.save(job);
        }
    }

    private String extractPdfText(byte[] bytes) {
        try (org.apache.pdfbox.pdmodel.PDDocument doc = org.apache.pdfbox.Loader.loadPDF(bytes)) {
            return new org.apache.pdfbox.text.PDFTextStripper().getText(doc);
        } catch (Exception e) {
            return "";
        }
    }
}
