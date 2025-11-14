package com.cwsynth.carwrapsynthboot.service;

import com.aliyun.imageseg20191230.Client;
import com.aliyun.imageseg20191230.models.SegmentCommonImageRequest;
import com.aliyun.imageseg20191230.models.SegmentCommonImageResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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

            // 处理mask：转换为纯黑白二值图
            log.info("开始处理mask，转换为纯黑白二值图...");
            String base64 = processMaskToBinary(imageBytes);
            log.info("成功处理并转换通用分割mask为Base64，长度: {}", base64.length());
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

    /**
     * 将mask图像转换为纯黑白二值图
     * 通义万相要求：
     * - 白色 (255,255,255) = 需要编辑的区域（车辆）
     * - 黑色 (0,0,0) = 不需要改变的区域（背景）
     *
     * @param maskBytes 原始mask图像字节
     * @return 处理后的Base64编码
     */
    private String processMaskToBinary(byte[] maskBytes) throws Exception {
        // 1. 读取原始mask图像
        BufferedImage originalMask = ImageIO.read(new ByteArrayInputStream(maskBytes));

        int width = originalMask.getWidth();
        int height = originalMask.getHeight();

        // 2. 创建新的RGB图像（确保是3通道RGB，不是RGBA）
        BufferedImage binaryMask = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // 3. 二值化处理
        // 根据阿里云官方文档：4通道PNG图的alpha通道就是mask
        // alpha = 255：前景（车辆）→ 白色
        // alpha = 0：背景 → 黑色
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = originalMask.getRGB(x, y);

                // 提取alpha通道
                int alpha = (pixel >> 24) & 0xff;

                // 只看alpha通道判断前景/背景
                // alpha > 127 认为是前景（车辆），设为白色
                // 否则认为是背景，设为黑色
                boolean isForeground = (alpha > 127);

                // 设置为纯黑或纯白
                int newPixel = isForeground ? 0xFFFFFF : 0x000000;
                binaryMask.setRGB(x, y, newPixel);
            }
        }

        // 4. 转换为PNG格式的Base64
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(binaryMask, "PNG", baos);
        byte[] processedBytes = baos.toByteArray();

        log.info("Mask处理完成：原始大小={}字节，处理后大小={}字节", maskBytes.length, processedBytes.length);

        return Base64.getEncoder().encodeToString(processedBytes);
    }
}

