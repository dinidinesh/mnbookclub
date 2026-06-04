package com.bookclub.service;
// src/main/java/com/example/service/S3Service.java


import com.bookclub.dto.EbookDTO;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import java.time.Duration;

@Service
public class S3Service {

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.s3.ebooks-folder}")
    private String ebooksFolder;

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    public S3Service(S3Client s3Client, S3Presigner s3Presigner) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
    }

    public List<EbookDTO> listEbooks() {
        try {
            System.out.println("Listing eBooks from S3 bucket: {}" + bucketName);
            ListObjectsV2Request request = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .prefix(ebooksFolder)
                    .build();

            ListObjectsV2Response response = s3Client.listObjectsV2(request);
            System.out.println("Got the response from S3: {}" + response);
            return response.contents().stream()
                    .filter(obj -> !obj.key().equals(ebooksFolder + "/"))
                    .map(this::convertToEbookDto)
                    .collect(Collectors.toList());
        }catch(Exception e){
            System.err.println("Error listing eBooks from S3: {}" + e.getMessage());
            throw new RuntimeException("Failed to list eBooks from S3", e);
        }
    }

    private EbookDTO convertToEbookDto(S3Object s3Object) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(s3Object.key())
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofHours(24))
                .getObjectRequest(getObjectRequest)
                .build();

        PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);

        return EbookDTO.builder()
                .ebookId(s3Object.key())
                .fileName(getFileName(s3Object.key()))
                .fileSize(formatFileSize(s3Object.size()))
                .downloadUrl(presignedRequest.url().toString())
                .build();
    }

    private String getFileName(String key) {
        return key.substring(key.lastIndexOf("/") + 1);
    }

    private String formatFileSize(long bytes) {
        if (bytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
        return String.format("%.1f %s", bytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}

