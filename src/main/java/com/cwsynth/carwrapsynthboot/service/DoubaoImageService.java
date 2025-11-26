package com.cwsynth.carwrapsynthboot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;

/**
 * 豆包AI图像生成服务
 * 使用豆包大模型进行车辆换色
 */
@Slf4j
@Service
public class DoubaoImageService {

    @Value("${doubao.api-key}")
    private String apiKey;

    @Value("${doubao.api-url:https://ark.cn-beijing.volces.com/api/v3/chat/completions}")
    private String apiUrl;

    @Value("${doubao.model:ep-20241126175859-vfsz9}")
    private String model;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MinioService minioService;

    public DoubaoImageService(MinioService minioService) {
        this.minioService = minioService;
    }

    /**
     * 使用豆包生成换色图片（不需要蒙版）
     *
     * @param originalImageFile 原始车辆图片
     * @param targetColor 目标颜色
     * @return 换色后的图片URL
     */
    public String generateRecoloredImage(File originalImageFile, String targetColor) {
        try {
            log.info("开始调用豆包API生成换色图片，目标颜色: {}", targetColor);

            // 1. 读取原图并转为Base64
            byte[] imageBytes = Files.readAllBytes(originalImageFile.toPath());
            String originalImageBase64 = Base64.getEncoder().encodeToString(imageBytes);

            // 2. 构建换色提示词
            String prompt = buildRecolorPrompt(targetColor);

            // 3. 调用豆包API
            String resultImageBase64 = callDoubaoAPI(originalImageBase64, prompt);

            if (resultImageBase64 == null || resultImageBase64.isEmpty()) {
                throw new RuntimeException("豆包API未返回图片数据");
            }

            // 4. 保存结果图片
            File resultFile = saveBase64ToFile(resultImageBase64);

            // 5. 上传到MinIO
            String objectName = "doubao_recolor/" + System.currentTimeMillis() + ".png";
            String resultUrl = minioService.uploadFile(resultFile, objectName);

            // 6. 清理临时文件
            resultFile.delete();

            log.info("豆包换色完成，结果URL: {}", resultUrl);
            return resultUrl;

        } catch (Exception e) {
            log.error("豆包换色失败", e);
            throw new RuntimeException("豆包换色失败: " + e.getMessage(), e);
        }
    }

    /**
     * 使用豆包生成贴图换色图片
     *
     * @param originalImageFile 原始车辆图片
     * @param textureImageFile 纹理图片
     * @param targetColor 目标颜色（可选）
     * @return 换色后的图片URL
     */
    public String generateTexturedImage(File originalImageFile, File textureImageFile, String targetColor) {
        try {
            log.info("开始调用豆包API生成贴图换色图片，颜色: {}", targetColor);

            // 1. 读取原图和纹理图并转为Base64
            byte[] originalBytes = Files.readAllBytes(originalImageFile.toPath());
            String originalImageBase64 = Base64.getEncoder().encodeToString(originalBytes);

            byte[] textureBytes = Files.readAllBytes(textureImageFile.toPath());
            String textureImageBase64 = Base64.getEncoder().encodeToString(textureBytes);

            // 2. 构建贴图提示词
            String prompt = buildTexturePrompt(targetColor);

            // 3. 调用豆包API（传入两张图片）
            String resultImageBase64 = callDoubaoAPIWithTexture(originalImageBase64, textureImageBase64, prompt);

            if (resultImageBase64 == null || resultImageBase64.isEmpty()) {
                throw new RuntimeException("豆包API未返回图片数据");
            }

            // 4. 保存结果图片
            File resultFile = saveBase64ToFile(resultImageBase64);

            // 5. 上传到MinIO
            String objectName = "doubao_texture/" + System.currentTimeMillis() + ".png";
            String resultUrl = minioService.uploadFile(resultFile, objectName);

            // 6. 清理临时文件
            resultFile.delete();

            log.info("豆包贴图完成，结果URL: {}", resultUrl);
            return resultUrl;

        } catch (Exception e) {
            log.error("豆包贴图失败", e);
            throw new RuntimeException("豆包贴图失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建换色提示词
     */
    private String buildRecolorPrompt(String targetColor) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请将这张车辆图片中的车身颜色改为").append(targetColor).append("。");
        prompt.append("要求：");
        prompt.append("1. 只改变车身颜色，不要改变车辆的形状、结构和其他部件；");
        prompt.append("2. 保持玻璃、轮胎、轮毂、车灯等部件的原有颜色和质感；");
        prompt.append("3. 新颜色应该自然融入车身，保持光影效果和高光反射；");
        prompt.append("4. 保持图片的清晰度和细节；");

        if (targetColor.contains("哑光") || targetColor.contains("磨砂")) {
            prompt.append("5. 车身表面应该呈现哑光/磨砂质感，减少高光反射；");
        } else if (targetColor.contains("金属") || targetColor.contains("珠光")) {
            prompt.append("5. 车身表面应该呈现金属质感，带有细微的金属颗粒效果；");
        } else if (targetColor.contains("亮") || targetColor.contains("高光")) {
            prompt.append("5. 车身表面应该呈现高光亮面效果，有明显的反射；");
        }

        prompt.append("请直接输出换色后的图片。");

        return prompt.toString();
    }

    /**
     * 构建贴图提示词
     */
    private String buildTexturePrompt(String targetColor) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请将第二张纹理图片的图案应用到第一张车辆图片的车身上。");
        prompt.append("要求：");
        prompt.append("1. 只在车身区域应用纹理，不要改变玻璃、轮胎、轮毂、车灯等部件；");
        prompt.append("2. 纹理应该自然贴合车身的曲面和形状；");
        prompt.append("3. 保持车身的光影效果，纹理应该随着车身的凹凸和光线变化；");
        prompt.append("4. 保持图片的清晰度和细节；");

        if (targetColor != null && !targetColor.isEmpty()) {
            prompt.append("5. 纹理的整体色调应该偏向").append(targetColor).append("；");
        }

        prompt.append("请直接输出应用纹理后的图片。");

        return prompt.toString();
    }

    /**
     * 调用豆包API（单图）
     */
    private String callDoubaoAPI(String imageBase64, String prompt) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpPost httpPost = new HttpPost(apiUrl);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + apiKey);

            // 构建请求体
            String requestBody = buildRequestBody(imageBase64, prompt);
            httpPost.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            log.info("发送请求到豆包API...");

            CloseableHttpResponse response = httpClient.execute(httpPost);
            try {
                int statusCode = response.getCode();
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

                log.info("豆包API响应状态码: {}", statusCode);

                if (statusCode != 200) {
                    log.error("豆包API请求失败，状态码: {}, 响应: {}", statusCode, responseBody);
                    throw new RuntimeException("豆包API请求失败: " + statusCode);
                }

                // 解析响应
                return parseResponse(responseBody);
            } finally {
                response.close();
            }

        } catch (Exception e) {
            log.error("调用豆包API失败", e);
            throw new RuntimeException("调用豆包API失败: " + e.getMessage(), e);
        }
    }

    /**
     * 调用豆包API（双图 - 用于贴图）
     */
    private String callDoubaoAPIWithTexture(String originalImageBase64, String textureImageBase64, String prompt) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpPost httpPost = new HttpPost(apiUrl);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + apiKey);

            // 构建双图请求体
            String requestBody = buildRequestBodyWithTexture(originalImageBase64, textureImageBase64, prompt);
            httpPost.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            log.info("发送贴图请求到豆包API...");

            CloseableHttpResponse response = httpClient.execute(httpPost);
            try {
                int statusCode = response.getCode();
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

                log.info("豆包API响应状态码: {}", statusCode);

                if (statusCode != 200) {
                    log.error("豆包API请求失败，状态码: {}, 响应: {}", statusCode, responseBody);
                    throw new RuntimeException("豆包API请求失败: " + statusCode);
                }

                // 解析响应
                return parseResponse(responseBody);
            } finally {
                response.close();
            }

        } catch (Exception e) {
            log.error("调用豆包API失败", e);
            throw new RuntimeException("调用豆包API失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建请求体（单图）
     */
    private String buildRequestBody(String imageBase64, String prompt) throws Exception {
        String requestJson = String.format("""
            {
                "model": "%s",
                "prompt": "%s",
                "image": ["data:image/jpeg;base64,%s"],
                "response_format": "b64_json",
                "size": "1024x1024"
            }
            """, model, prompt.replace("\"", "\\\""), imageBase64);

        return requestJson;
    }

    /**
     * 构建请求体（双图 - 用于贴图）
     */
    private String buildRequestBodyWithTexture(String originalImageBase64, String textureImageBase64, String prompt) throws Exception {
        String requestJson = String.format("""
            {
                "model": "%s",
                "prompt": "%s",
                "image": ["data:image/jpeg;base64,%s", "data:image/jpeg;base64,%s"],
                "response_format": "b64_json",
                "size": "1024x1024"
            }
            """, model, prompt.replace("\"", "\\\""), originalImageBase64, textureImageBase64);

        return requestJson;
    }

    /**
     * 解析API响应
     */
    private String parseResponse(String responseBody) throws Exception {
        JsonNode rootNode = objectMapper.readTree(responseBody);

        // 检查是否有错误
        if (rootNode.has("error")) {
            String errorMsg = rootNode.get("error").get("message").asText();
            throw new RuntimeException("豆包API返回错误: " + errorMsg);
        }

        // 提取图片数据 - 图像生成API格式
        JsonNode dataNode = rootNode.get("data");
        if (dataNode == null || dataNode.size() == 0) {
            throw new RuntimeException("豆包API响应中没有data字段");
        }

        // 获取第一张图片的b64_json
        JsonNode firstImage = dataNode.get(0);
        if (firstImage.has("b64_json")) {
            return firstImage.get("b64_json").asText();
        }

        // 如果是URL格式
        if (firstImage.has("url")) {
            String imageUrl = firstImage.get("url").asText();
            log.info("豆包返回图片URL: {}", imageUrl);
            return downloadImageToBase64(imageUrl);
        }

        log.error("无法从豆包响应中提取图片数据");
        log.debug("完整响应: {}", responseBody);
        throw new RuntimeException("豆包API响应格式不符合预期");
    }

    /**
     * 下载图片URL并转为Base64
     */
    private String downloadImageToBase64(String imageUrl) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            org.apache.hc.client5.http.classic.methods.HttpGet httpGet =
                new org.apache.hc.client5.http.classic.methods.HttpGet(imageUrl);

            CloseableHttpResponse response = httpClient.execute(httpGet);
            try {
                byte[] imageBytes = EntityUtils.toByteArray(response.getEntity());
                return Base64.getEncoder().encodeToString(imageBytes);
            } finally {
                response.close();
            }
        }
    }

    /**
     * 将Base64保存为文件
     */
    private File saveBase64ToFile(String base64Data) throws Exception {
        byte[] imageBytes = Base64.getDecoder().decode(base64Data);
        
        // 检测图片格式
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
        
        File tempFile = File.createTempFile("doubao_result_", ".png");
        
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(imageBytes);
        }
        
        log.info("豆包结果图片已保存到临时文件: {}", tempFile.getAbsolutePath());
        return tempFile;
    }
}

