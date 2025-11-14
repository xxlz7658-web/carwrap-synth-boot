package com.cwsynth.carwrapsynthboot.service;

import com.aliyun.com.viapi.FileUtils;
import com.aliyuncs.exceptions.ClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

/**
 * 阿里云VIAPI文件上传服务
 * 使用viapi-utils将文件上传到阿里云官方临时OSS
 */
@Slf4j
@Service
public class ViapiFileService {

    @Value("${aliyun.vision.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.vision.access-key-secret}")
    private String accessKeySecret;

    private FileUtils fileUtils;

    @PostConstruct
    public void init() throws ClientException {
        log.info("初始化VIAPI FileUtils...");
        fileUtils = FileUtils.getInstance(accessKeyId, accessKeySecret);
        log.info("VIAPI FileUtils初始化完成");
    }

    /**
     * 上传文件到阿里云官方临时OSS
     * 
     * @param filePath 本地文件路径
     * @return OSS URL
     */
    public String upload(String filePath) {
        try {
            log.info("开始上传文件到阿里云官方OSS: {}", filePath);
            String ossUrl = fileUtils.upload(filePath);
            log.info("文件上传成功，OSS URL: {}", ossUrl);
            return ossUrl;
        } catch (Exception e) {
            log.error("上传文件到阿里云OSS失败", e);
            throw new RuntimeException("上传文件失败: " + e.getMessage(), e);
        }
    }
}

