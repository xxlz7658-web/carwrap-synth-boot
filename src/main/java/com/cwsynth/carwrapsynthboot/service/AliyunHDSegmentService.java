package com.cwsynth.carwrapsynthboot.service;

import com.aliyun.imageseg20191230.Client;
import com.aliyun.imageseg20191230.models.SegmentHDCommonImageRequest;
import com.aliyun.imageseg20191230.models.SegmentHDCommonImageResponse;
import com.aliyun.imageseg20191230.models.GetAsyncJobResultRequest;
import com.aliyun.imageseg20191230.models.GetAsyncJobResultResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Base64;

/**
 * 阿里云视觉智能服务 - 通用高清分割（异步API）
 * 支持车辆部件分层提取：车身、玻璃、轮胎、轮毂
 */
@Slf4j
@Service
public class AliyunHDSegmentService {

    @Value("${aliyun.vision.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.vision.access-key-secret}")
    private String accessKeySecret;

    private Client client;

    /**
     * 车辆部件掩码结果
     */
    public static class VehiclePartsMasks {
        public String bodyMask;      // 车身掩码
        public String glassMask;     // 玻璃掩码
        public String tireMask;      // 轮胎掩码
        public String wheelMask;     // 轮毂掩码
        public String fullMask;      // 完整车辆掩码
    }

    @PostConstruct
    public void init() throws Exception {
        log.info("初始化阿里云视觉智能高清分割客户端...");
        
        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setEndpoint("imageseg.cn-shanghai.aliyuncs.com");
        
        client = new Client(config);
        log.info("阿里云视觉智能高清分割客户端初始化完成");
    }

    /**
     * 通用高清分割（异步）- 获取车辆前景mask并进行部件分层
     */
    public VehiclePartsMasks segmentVehicleWithParts(String imageUrl) {
        try {
            log.info("开始调用阿里云通用高清分割API，图片URL: {}", imageUrl);

            // 提交异步任务
            SegmentHDCommonImageRequest request = new SegmentHDCommonImageRequest()
                    .setImageUrl(imageUrl);

            SegmentHDCommonImageResponse response = client.segmentHDCommonImage(request);

            log.info("阿里云通用高清分割API调用完成");
            
            if (response.getBody() == null) {
                throw new RuntimeException("API响应Body为空");
            }

            log.info("API响应 - RequestId: {}, Message: {}", 
                    response.getBody().getRequestId(), 
                    response.getBody().getMessage());

            // 高清分割是异步API，需要轮询查询结果
            String message = response.getBody().getMessage();
            if (message != null && message.contains("异步调用")) {
                log.info("检测到异步调用，开始轮询查询结果...");
                String jobId = response.getBody().getRequestId();
                return waitForAsyncResult(jobId);
            }

            throw new RuntimeException("API未返回异步调用标识");

        } catch (Exception e) {
            log.error("通用高清分割失败", e);
            throw new RuntimeException("通用高清分割失败: " + e.getMessage(), e);
        }
    }

    /**
     * 简化版本：仅获取完整车辆掩码
     */
    public String segmentVehicle(String imageUrl) {
        VehiclePartsMasks parts = segmentVehicleWithParts(imageUrl);
        return parts.fullMask;
    }

    /**
     * 轮询查询异步任务结果
     */
    private VehiclePartsMasks waitForAsyncResult(String jobId) throws Exception {
        log.info("开始轮询异步任务结果，JobId: {}", jobId);
        
        int maxRetries = 30;
        int retryInterval = 2000;
        
        for (int i = 0; i < maxRetries; i++) {
            try {
                Thread.sleep(retryInterval);
                log.info("第{}次查询任务状态...", i + 1);
                
                GetAsyncJobResultRequest request = new GetAsyncJobResultRequest().setJobId(jobId);
                GetAsyncJobResultResponse response = client.getAsyncJobResult(request);
                
                if (response.getBody() == null || response.getBody().getData() == null) {
                    log.warn("查询结果为空，继续等待...");
                    continue;
                }
                
                String status = response.getBody().getData().getStatus();
                log.info("任务状态: {}", status);
                
                if ("PROCESS_SUCCESS".equals(status)) {
                    log.info("任务处理成功！");
                    String resultJson = response.getBody().getData().getResult();
                    log.info("获取到结果JSON，长度: {}", resultJson != null ? resultJson.length() : 0);
                    
                    String maskImageURL = extractImageUrlFromResult(resultJson);
                    if (maskImageURL == null || maskImageURL.isEmpty()) {
                        throw new RuntimeException("无法从结果中提取ImageUrl");
                    }
                    
                    log.info("成功获取mask图像URL");
                    byte[] maskBytes = downloadMaskImage(maskImageURL);
                    BufferedImage maskImage = ImageIO.read(new ByteArrayInputStream(maskBytes));
                    VehiclePartsMasks parts = extractVehicleParts(maskImage);
                    log.info("车辆部件分层提取完成");
                    return parts;
                    
                } else if ("PROCESS_FAILED".equals(status)) {
                    String errorMsg = response.getBody().getData().getErrorMessage();
                    log.error("任务处理失败: {}", errorMsg);
                    throw new RuntimeException("异步任务失败: " + errorMsg);
                    
                } else if ("PROCESSING".equals(status)) {
                    log.info("任务处理中，继续等待...");
                    continue;
                    
                } else {
                    log.warn("未知任务状态: {}, 继续等待...", status);
                    continue;
                }
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("任务轮询被中断", e);
            }
        }
        
        throw new RuntimeException("异步任务超时，已等待" + (maxRetries * retryInterval / 1000) + "秒");
    }

    private String extractImageUrlFromResult(String resultJson) {
        if (resultJson == null || resultJson.isEmpty()) {
            return null;
        }
        
        log.info("完整结果JSON: {}", resultJson);
        
        try {
            String[] possibleKeys = {"ImageURL", "ImageUrl", "imageUrl", "imageURL", "Url", "url"};
            
            for (String key : possibleKeys) {
                int urlIndex = resultJson.indexOf("\"" + key + "\"");
                if (urlIndex != -1) {
                    log.info("找到字段: {}", key);
                    int colonIndex = resultJson.indexOf(":", urlIndex);
                    int startQuote = resultJson.indexOf("\"", colonIndex);
                    
                    if (startQuote == -1) {
                        continue;
                    }
                    
                    int endQuote = resultJson.indexOf("\"", startQuote + 1);
                    
                    if (endQuote != -1) {
                        String imageUrl = resultJson.substring(startQuote + 1, endQuote);
                        imageUrl = imageUrl.replace("\\/", "/");
                        log.info("成功提取ImageUrl，长度: {}", imageUrl.length());
                        return imageUrl;
                    }
                }
            }
            
            log.error("所有可能的字段名都未找到");
            log.error("尝试的字段: {}", String.join(", ", possibleKeys));
            
        } catch (Exception e) {
            log.error("解析结果JSON失败", e);
        }
        
        return null;
    }

    /**
     * 提取车辆各部件掩码
     */
    private VehiclePartsMasks extractVehicleParts(BufferedImage maskImage) throws Exception {
        log.info("开始车辆部件分层提取...");
        
        int width = maskImage.getWidth();
        int height = maskImage.getHeight();

        BufferedImage bodyMask = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        BufferedImage glassMask = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        BufferedImage tireMask = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        BufferedImage wheelMask = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        BufferedImage fullMask = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int bodyPixels = 0, glassPixels = 0, tirePixels = 0, wheelPixels = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = maskImage.getRGB(x, y);
                int alpha = (pixel >> 24) & 0xff;

                if (alpha > 127) {
                    int r = (pixel >> 16) & 0xff;
                    int g = (pixel >> 8) & 0xff;
                    int b = pixel & 0xff;

                    float[] hsv = Color.RGBtoHSB(r, g, b, null);
                    float h = hsv[0];
                    float s = hsv[1];
                    float v = hsv[2];

                    boolean isGlass = (s < 0.1f && alpha > 100 && alpha < 255);
                    boolean isTire = (h >= 0 && h <= 0.083f && v < 0.4f);
                    boolean isWheel = (v > 0.7f && s < 0.2f);
                    boolean isBody = !isGlass && !isTire && !isWheel && (s >= 0.1f || v >= 0.2f);

                    fullMask.setRGB(x, y, 0xFFFFFF);
                    
                    if (isBody) {
                        bodyMask.setRGB(x, y, 0xFFFFFF);
                        bodyPixels++;
                    } else if (isGlass) {
                        glassMask.setRGB(x, y, 0xFFFFFF);
                        glassPixels++;
                    } else if (isTire) {
                        tireMask.setRGB(x, y, 0xFFFFFF);
                        tirePixels++;
                    } else if (isWheel) {
                        wheelMask.setRGB(x, y, 0xFFFFFF);
                        wheelPixels++;
                    } else {
                        bodyMask.setRGB(x, y, 0xFFFFFF);
                        bodyPixels++;
                    }
                } else {
                    bodyMask.setRGB(x, y, 0x000000);
                    glassMask.setRGB(x, y, 0x000000);
                    tireMask.setRGB(x, y, 0x000000);
                    wheelMask.setRGB(x, y, 0x000000);
                    fullMask.setRGB(x, y, 0x000000);
                }
            }
        }

        log.info("部件分层统计 - 车身:{}px, 玻璃:{}px, 轮胎:{}px, 轮毂:{}px", 
                bodyPixels, glassPixels, tirePixels, wheelPixels);

        VehiclePartsMasks parts = new VehiclePartsMasks();
        parts.bodyMask = imageToBase64(bodyMask);
        parts.glassMask = imageToBase64(glassMask);
        parts.tireMask = imageToBase64(tireMask);
        parts.wheelMask = imageToBase64(wheelMask);
        parts.fullMask = imageToBase64(fullMask);

        return parts;
    }

    /**
     * 下载mask图像
     */
    private byte[] downloadMaskImage(String imageUrl) throws Exception {
        if (imageUrl.startsWith("data:image")) {
            String[] parts = imageUrl.split(",");
            if (parts.length > 1) {
                return Base64.getDecoder().decode(parts[1]);
            }
        }

        URL url = new URL(imageUrl);
        try (InputStream in = url.openStream()) {
            return in.readAllBytes();
        }
    }

    /**
     * 将BufferedImage转换为Base64
     */
    private String imageToBase64(BufferedImage image) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        return Base64.getEncoder().encodeToString(baos.toByteArray());
    }
}

