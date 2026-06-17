package com.spendlens.controller;

import com.spendlens.domain.ImportJob;
import com.spendlens.domain.Statement;
import com.spendlens.domain.User;
import com.spendlens.dto.response.*;
import com.spendlens.exception.ResourceNotFoundException;
import com.spendlens.repository.ImportJobRepository;
import com.spendlens.repository.StatementRepository;
import com.spendlens.repository.UserRepository;
import com.spendlens.repository.TransactionRepository;
import com.spendlens.service.ImportJobService;
import com.spendlens.service.S3Service;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/statements")
public class StatementController {

    private final StatementRepository statementRepository;
    private final ImportJobRepository importJobRepository;
    private final UserRepository userRepository;
    private final S3Service s3Service;
    private final ImportJobService importJobService;
    private final com.spendlens.service.StatementService statementService;

    public StatementController(StatementRepository statementRepository,
                                ImportJobRepository importJobRepository,
                                UserRepository userRepository,
                                S3Service s3Service,
                                ImportJobService importJobService,
                                com.spendlens.service.StatementService statementService) {
        this.statementRepository = statementRepository;
        this.importJobRepository = importJobRepository;
        this.userRepository = userRepository;
        this.s3Service = s3Service;
        this.importJobService = importJobService;
        this.statementService = statementService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<UploadResponse>> upload(
            @RequestParam("file") MultipartFile file,
            Authentication auth) throws Exception {

        UUID userId = UUID.fromString(auth.getName());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String originalFilename = file.getOriginalFilename() != null
                ? file.getOriginalFilename().toLowerCase() : "";
        boolean isPdf = originalFilename.endsWith(".pdf");
        boolean isCsv = originalFilename.endsWith(".csv");
        if (!isPdf && !isCsv) {
            throw new IllegalArgumentException("Only PDF and CSV files are supported.");
        }
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty.");
        }

        String s3Key = s3Service.upload(userId, file);

        Statement statement = new Statement();
        statement.setUser(user);
        statement.setFilename(file.getOriginalFilename());
        statement.setS3Key(s3Key);
        statement.setFileType(getExtension(file.getOriginalFilename()));
        Statement saved = statementRepository.save(statement);

        ImportJob job = new ImportJob();
        job.setStatement(saved);
        ImportJob savedJob = importJobRepository.save(job);

        importJobService.processJob(savedJob.getId());

        return ResponseEntity.accepted()
                .body(ApiResponse.ok(new UploadResponse(savedJob.getId(), saved.getId())));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StatementResponse>>> list(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        List<StatementResponse> result = statementRepository
                .findByUserIdOrderByUploadedAtDesc(userId)
                .stream()
                .map(s -> new StatementResponse(s.getId(), s.getFilename(), s.getBankName(),
                        s.getFileType(), s.getPeriodStart(), s.getPeriodEnd(), s.getUploadedAt()))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/{id}/jobs")
    public ResponseEntity<ApiResponse<List<ImportJobStatusResponse>>> jobs(
            @PathVariable UUID id, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        Statement statement = statementRepository.findByIdWithUser(id)
                .orElseThrow(() -> new ResourceNotFoundException("Statement not found"));
        if (!statement.getUser().getId().equals(userId)) {
            throw new com.spendlens.exception.AccessDeniedException("Access denied");
        }
        List<ImportJobStatusResponse> jobs = importJobRepository.findByStatementId(id)
                .stream()
                .map(j -> new ImportJobStatusResponse(j.getId(), j.getStatus().name(),
                        j.getTxTotal(), j.getTxImported(), j.getTxSkipped(),
                        j.getErrorCode(), j.getErrorMessage()))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(jobs));
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<ApiResponse<ImportJobStatusResponse>> jobStatus(
            @PathVariable UUID jobId, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        ImportJob job = importJobRepository.findByIdWithDetails(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!job.getStatement().getUser().getId().equals(userId)) {
            throw new com.spendlens.exception.AccessDeniedException("Access denied");
        }
        ImportJobStatusResponse resp = new ImportJobStatusResponse(
                job.getId(), job.getStatus().name(),
                job.getTxTotal(), job.getTxImported(), job.getTxSkipped(),
                job.getErrorCode(), job.getErrorMessage());
        return ResponseEntity.ok(ApiResponse.ok(resp));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        statementService.deleteStatement(id, userId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    private String getExtension(String filename) {
        if (filename == null) return "unknown";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1).toUpperCase() : "unknown";
    }
}
