package com.cwsynth.carwrapsynthboot.service;

import io.minio.*;
import io.minio.errors.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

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
        log.info("初始化MinIO客户端，endpoint: {}, bucket: {}", endpoint, bucketName);
        
        minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
        
        // 确保bucket存在
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );
            
            if (!exists) {
                log.info("Bucket {} 不存在，正在创建...", bucketName);
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(bucketName).build()
                );
                
                // 设置bucket为公开读
                String policy = """
                    {
                        "Version": "2012-10-17",
                        "Statement": [
                            {
                                "Effect": "Allow",
                                "Principal": {"AWS": "*"},
                                "Action": ["s3:GetObject"],
                                "Resource": ["arn:aws:s3:::%s/*"]
                            }
                        ]
                    }
                    """.formatted(bucketName);
                
                minioClient.setBucketPolicy(
                        SetBucketPolicyArgs.builder()
                                .bucket(bucketName)
                                .config(policy)
                                .build()
                );
                
                log.info("Bucket {} 创建成功并设置为公开读", bucketName);
            } else {
                log.info("Bucket {} 已存在", bucketName);
            }
        } catch (Exception e) {
            log.error("初始化MinIO bucket失败", e);
            throw new RuntimeException("初始化MinIO失败: " + e.getMessage(), e);
        }
        
        log.info("MinIO客户端初始化完成");
    }

    /**
     * 上传图片并返回公开访问URL
     * 
     * @param imageBytes 图片字节数组
     * @param contentType 内容类型（如 image/jpeg）
     * @return 公开访问URL
     */
    public String uploadImage(byte[] imageBytes, String contentType) {
        try {
            // 生成唯一文件名
            String fileName = "car-" + UUID.randomUUID() + ".jpg";
            
            log.info("开始上传图片到MinIO，文件名: {}, 大小: {} bytes", fileName, imageBytes.length);
            
            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(new ByteArrayInputStream(imageBytes), imageBytes.length, -1)
                            .contentType(contentType != null ? contentType : "image/jpeg")
                            .build()
            );
            
            // 构建公开访问URL
            String url = publicUrl + "/" + bucketName + "/" + fileName;
            log.info("图片上传成功，URL: {}", url);
            
            return url;
            
        } catch (Exception e) {
            log.error("上传图片到MinIO失败", e);
            throw new RuntimeException("上传图片失败: " + e.getMessage(), e);
        }
    }

    /**
     * 删除文件
     * 
     * @param fileName 文件名
     */
    public void deleteFile(String fileName) {
        try {
            log.info("删除MinIO文件: {}", fileName);
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .build()
            );
            log.info("文件删除成功: {}", fileName);
        } catch (Exception e) {
            log.warn("删除MinIO文件失败: {}", fileName, e);
        }
    }

    /**
     * 从URL提取文件名
     * 
     * @param url MinIO URL
     * @return 文件名
     */
    public String extractFileName(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        String[] parts = url.split("/");
        return parts[parts.length - 1];
    }
}

