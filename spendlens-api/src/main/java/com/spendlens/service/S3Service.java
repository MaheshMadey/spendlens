package com.spendlens.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.ServerSideEncryption;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class S3Service {

    private static final String LOCAL_PREFIX = "local://";

    private final S3Client s3Client;
    private final String bucket;
    private final boolean localEnabled;
    private final Path localDir;

    public S3Service(S3Client s3Client,
                     @Value("${aws.s3.bucket}") String bucket,
                     @Value("${storage.local.enabled:false}") boolean localEnabled,
                     @Value("${storage.local.path:uploads}") String localPath) throws IOException {
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.localEnabled = localEnabled;
        this.localDir = Path.of(localPath).toAbsolutePath();
        if (localEnabled) {
            Files.createDirectories(this.localDir);
        }
    }

    public String upload(UUID userId, MultipartFile file) throws Exception {
        String key = "statements/" + userId + "/" + UUID.randomUUID() + "/" + file.getOriginalFilename();

        if (localEnabled) {
            Path dest = localDir.resolve(key);
            Files.createDirectories(dest.getParent());
            Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
            return LOCAL_PREFIX + key;
        }

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .contentType(file.getContentType())
                        .serverSideEncryption(ServerSideEncryption.AES256)
                        .build(),
                RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        return key;
    }

    public void delete(String s3Key) throws IOException {
        if (s3Key != null && s3Key.startsWith(LOCAL_PREFIX)) {
            Path file = localDir.resolve(s3Key.substring(LOCAL_PREFIX.length()));
            Files.deleteIfExists(file);
            return;
        }
        if (s3Key != null) {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(s3Key)
                    .build());
        }
    }

    public InputStream download(String s3Key) throws IOException {
        if (s3Key.startsWith(LOCAL_PREFIX)) {
            Path file = localDir.resolve(s3Key.substring(LOCAL_PREFIX.length()));
            return Files.newInputStream(file);
        }
        return s3Client.getObject(GetObjectRequest.builder()
                .bucket(bucket)
                .key(s3Key)
                .build());
    }
}
