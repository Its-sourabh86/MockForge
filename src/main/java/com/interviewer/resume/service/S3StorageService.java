package com.interviewer.resume.service;

import com.interviewer.resume.config.StorageProperties;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/**
 * Handles file upload and deletion against an S3-compatible object store (MinIO/S3/R2).
 */
@Service
public class S3StorageService {

    private static final Logger log = LoggerFactory.getLogger(S3StorageService.class);

    private final S3Client s3Client;
    private final StorageProperties props;
    private volatile boolean bucketVerified = false;

    public S3StorageService(S3Client s3Client, StorageProperties props) {
        this.s3Client = s3Client;
        this.props = props;
    }

    /**
     * Uploads a resume file under {@code resumes/{userId}/{uuid}-{sanitizedFilename}}
     * and returns the resulting object storage key.
     */
    public String uploadResume(UUID userId, String originalFilename, String contentType, byte[] bytes) {
        ensureBucketExists();

        String safeName = sanitizeFilename(originalFilename);
        String key = "resumes/%s/%s-%s".formatted(userId, UUID.randomUUID(), safeName);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(props.getBucket())
                .key(key)
                .contentType(contentType)
                .contentLength((long) bytes.length)
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(bytes));
        log.debug("Uploaded resume object key={} size={} bytes", key, bytes.length);
        return key;
    }

    /**
     * Deletes an object by key (used for cleanup if DB persistence fails after upload).
     */
    public void deleteQuietly(String key) {
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(props.getBucket())
                    .key(key)
                    .build());
        } catch (Exception ex) {
            log.warn("Failed to delete storage object key={}: {}", key, ex.getMessage());
        }
    }

    private void ensureBucketExists() {
        if (bucketVerified) {
            return;
        }
        synchronized (this) {
            if (bucketVerified) {
                return;
            }
            String bucket = props.getBucket();
            try {
                s3Client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
                bucketVerified = true;
            } catch (NoSuchBucketException ex) {
                if (!props.isAutoCreateBucket()) {
                    throw ex;
                }
                log.info("Creating missing storage bucket={}", bucket);
                s3Client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
                bucketVerified = true;
            }
        }
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "resume.pdf";
        }
        String base = filename.replaceAll(".*[/\\\\]", "");
        String cleaned = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        return cleaned.isBlank() ? "resume" : cleaned;
    }
}
