package com.cwsynth.carwrapsynthboot.service;

import com.aliyun.imageseg20191230.Client;
import com.aliyun.imageseg20191230.models.SegmentCommonImageRequest;
import com.aliyun.imageseg20191230.models.SegmentCommonImageResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.net.URL;
import java.util.Base64;

/**
 * 阿里云视觉智能服务 - 通用分割
 */
@Slf4j
@Service
public class AliyunVisionService {

    @Value("${aliyun.vision.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.vision.access-key-secret}")
    private String accessKeySecret;

    private Client client;

    @PostConstruct
    public void init() throws Exception {
        log.info("初始化阿里云视觉智能客户端...");
        
        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setEndpoint("imageseg.cn-shanghai.aliyuncs.com");
        
        client = new Client(config);
        log.info("阿里云视觉智能客户端初始化完成");
    }

    /**
     * 通用分割 - 获取前景物体mask
     *
     * @param imageUrl 图片的公开访问URL
     * @return mask图像的Base64编码
     */
    public String segmentVehicle(String imageUrl) {
        try {
            log.info("开始调用阿里云通用分割API，图片URL: {}", imageUrl);

            // 创建请求 - 使用通用分割
            SegmentCommonImageRequest request = new SegmentCommonImageRequest()
                    .setImageURL(imageUrl);

            // 调用API
            SegmentCommonImageResponse response = client.segmentCommonImage(request);

            log.info("阿里云通用分割API调用成功");
            log.debug("API响应: {}", response.getBody());

            // 获取mask图像URL
            String maskImageURL = response.getBody().getData().getImageURL();

            if (maskImageURL == null || maskImageURL.isEmpty()) {
                log.error("API返回的ImageURL为空");
                throw new RuntimeException("通用分割失败: 未返回mask图像");
            }

            // 如果返回的是data URI，提取Base64部分
            if (maskImageURL.startsWith("data:image")) {
                String[] parts = maskImageURL.split(",");
                if (parts.length > 1) {
                    log.info("成功获取通用分割mask（data URI），Base64长度: {}", parts[1].length());
                    return parts[1];
                }
            }

            // 如果返回的是URL，下载图片并转换为Base64
            log.info("mask返回的是URL，开始下载: {}", maskImageURL);
            byte[] imageBytes = downloadImage(maskImageURL);
            String base64 = Base64.getEncoder().encodeToString(imageBytes);
            log.info("成功下载并转换通用分割mask为Base64，长度: {}", base64.length());
            return base64;

        } catch (Exception e) {
            log.error("通用分割失败", e);
            throw new RuntimeException("通用分割失败: " + e.getMessage(), e);
        }
    }

    /**
     * 下载图片
     */
    private byte[] downloadImage(String imageUrl) throws Exception {
        URL url = new URL(imageUrl);
        try (InputStream in = url.openStream()) {
            return in.readAllBytes();
        }
    }
}

