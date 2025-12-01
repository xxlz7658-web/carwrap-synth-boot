package com.cwsynth.carwrapsynthboot.service;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * MinIO对象存储服务
 */
@Slf4j
@Service
public class MinioService {

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.access-key}")
    private String accessKey;

    @Value("${minio.secret-key}")
    private String secretKey;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${minio.public-url}")
    private String publicUrl;

    private MinioClient minioClient;

    @PostConstruct
    public void init() {
        log.info("初始化MinIO客户端...");
        minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
        log.info("MinIO客户端初始化完成，endpoint: {}, bucket: {}", endpoint, bucketName);
    }

    /**
     * 上传文件到MinIO
     *
     * @param file 本地文件
     * @param objectName 对象名称（文件在MinIO中的路径）
     * @return 公开访问URL
     */
    public String uploadFile(File file, String objectName) throws IOException, MinioException, NoSuchAlgorithmException, InvalidKeyException {
        return uploadFile(file, objectName, null);
    }

    /**
     * 上传文件到MinIO（指定Content-Type）
     *
     * @param file 本地文件
     * @param objectName 对象名称（文件在MinIO中的路径）
     * @param contentType 文件类型（为null时自动判断）
     * @return 公开访问URL
     */
    public String uploadFile(File file, String objectName, String contentType) throws IOException, MinioException, NoSuchAlgorithmException, InvalidKeyException {
        try (InputStream inputStream = new FileInputStream(file)) {
            log.info("开始上传文件到MinIO: {}", objectName);

            // 确定Content-Type
            if (contentType == null || contentType.isEmpty()) {
                contentType = getContentType(file.getName());
            }

            // ... existing code ...
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, file.length(), -1)
                            .contentType(contentType)
                            .build()
            );

            // 构建公开访问URL
            String url = publicUrl + "/" + bucketName + "/" + objectName;
            log.info("文件上传成功，Content-Type: {}, URL: {}", contentType, url);
            return url;
        }
    }

    /**
     * 根据文件名获取Content-Type
     */
    private String getContentType(String fileName) {
        if (fileName.endsWith(".mp4")) {
            return "video/mp4";
        } else if (fileName.endsWith(".mpeg")) {
            return "video/mpeg";
        } else if (fileName.endsWith(".webm")) {
            return "video/webm";
        } else if (fileName.endsWith(".mkv")) {
            return "video/x-matroska";
        } else if (fileName.endsWith(".png")) {
            return "image/png";
        } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (fileName.endsWith(".gif")) {
            return "image/gif";
        }
        return "application/octet-stream";
    }
}

