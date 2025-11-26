package com.cwsynth.carwrapsynthboot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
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

            // 1. 读取原图并转为Base64，获取尺寸
            byte[] imageBytes = Files.readAllBytes(originalImageFile.toPath());
            String originalImageBase64 = Base64.getEncoder().encodeToString(imageBytes);

            BufferedImage originalImage = ImageIO.read(originalImageFile);
            int width = originalImage.getWidth();
            int height = originalImage.getHeight();
            log.info("获取原图尺寸：{}×{}像素", width, height);

            // 2. 构建换色提示词（包含尺寸信息）
            String prompt = buildRecolorPrompt(targetColor, width, height);

            // 3. 调用豆包API（传入宽高参数）
            String resultImageBase64 = callDoubaoAPI(originalImageBase64, prompt, width, height);

            if (resultImageBase64 == null || resultImageBase64.isEmpty()) {
                throw new RuntimeException("豆包API未返回图片数据");
            }

            // 4. 保存结果图片
            File resultFile = saveBase64ToFile(resultImageBase64);

            // 5. 上传到MinIO
            String objectName = "doubao_recolor/" + System.currentTimeMillis() + ".png";
            String resultUrl = minioService.uploadFile(resultFile, objectName);

            // 6. 清理临时文件
            if (!resultFile.delete()) {
                log.warn("临时文件清理失败，文件路径：{}", resultFile.getAbsolutePath());
            }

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

            // 1. 读取原图和纹理图并转为Base64，获取尺寸
            byte[] originalBytes = Files.readAllBytes(originalImageFile.toPath());
            String originalImageBase64 = Base64.getEncoder().encodeToString(originalBytes);

            byte[] textureBytes = Files.readAllBytes(textureImageFile.toPath());
            String textureImageBase64 = Base64.getEncoder().encodeToString(textureBytes);

            BufferedImage originalImage = ImageIO.read(originalImageFile);
            int width = originalImage.getWidth();
            int height = originalImage.getHeight();
            log.info("获取原图尺寸：{}×{}像素", width, height);

            // 2. 构建贴图提示词（包含尺寸信息）
            String prompt = buildTexturePrompt(targetColor, width, height);

            // 3. 调用豆包API（传入两张图片和宽高参数）
            String resultImageBase64 = callDoubaoAPIWithTexture(originalImageBase64, textureImageBase64, prompt, width, height);

            if (resultImageBase64 == null || resultImageBase64.isEmpty()) {
                throw new RuntimeException("豆包API未返回图片数据");
            }

            // 4. 保存结果图片
            File resultFile = saveBase64ToFile(resultImageBase64);

            // 5. 上传到MinIO
            String objectName = "doubao_texture/" + System.currentTimeMillis() + ".png";
            String resultUrl = minioService.uploadFile(resultFile, objectName);

            // 6. 清理临时文件
            if (!resultFile.delete()) {
                log.warn("临时文件清理失败，文件路径：{}", resultFile.getAbsolutePath());
            }

            log.info("豆包贴图完成，结果URL: {}", resultUrl);
            return resultUrl;

        } catch (Exception e) {
            log.error("豆包贴图失败", e);
            throw new RuntimeException("豆包贴图失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建换色提示词（增强形状和尺寸锁定）
     */
    private String buildRecolorPrompt(String targetColor, int width, int height) {
        return String.format(
                "严格1:1保留原图中车辆的所有形状、轮廓、车身线条、比例和细节，仅将车辆的车身颜色更换为%s，" +
                        "背景、车窗、轮胎、车灯、门把手及所有装饰件完全保留原样，不改变车辆比例，不增减任何部件，" +
                        "颜色过渡自然，符合原车车漆质感，车身光泽与原车一致。" +
                        "图片尺寸强制为%d×%d像素，与原图完全一致，不拉伸、不裁剪、不变形，清晰度和画质与原图匹配。%s",
                targetColor,
                width,
                height,
                getTextureHint(targetColor)
        );
    }

    /**
     * 根据颜色描述获取质感提示
     */
    private String getTextureHint(String color) {
        if (color.contains("哑光") || color.contains("磨砂")) {
            return "车身表面呈现哑光/磨砂质感，减少高光反射，无明显镜面效果。";
        } else if (color.contains("金属") || color.contains("珠光")) {
            return "车身表面呈现金属/珠光质感，带有细微的金属颗粒反光效果，光泽自然。";
        } else if (color.contains("亮") || color.contains("高光")) {
            return "车身表面呈现高光亮面效果，有明显的环境反射，镜面质感强烈。";
        }
        return "保留原厂车漆的自然光泽感，高光和阴影过渡符合原车曲面。";
    }

    /**
     * 构建贴图提示词（增强形状和尺寸锁定）
     */
    private String buildTexturePrompt(String targetColor, int width, int height) {
        String colorHint = (targetColor != null && !targetColor.isEmpty())
                ? "纹理的整体色调偏向" + targetColor + "，纹理颜色与车身曲面融合自然。"
                : "纹理颜色保持原图纹理的色调，与车身曲面融合自然。";

        return String.format(
                "将第二张纹理图片的图案精准应用到第一张车辆图片的车身上，纹理需贴合车身的曲面和弧度，无拉伸变形。" +
                        "严格1:1保留车辆的原始外形、车身线条、轮毂样式、车窗玻璃、车灯、门把手及所有装饰件的形状和细节，" +
                        "不改变车辆比例，不增减任何部件，背景无变化，不修改车身轮廓和结构。" +
                        "图片尺寸强制为%d×%d像素，与原图完全一致，不拉伸、不裁剪、不变形。%s",
                width,
                height,
                colorHint
        );
    }

    /**
     * 调用豆包API（单图，传入宽高参数）
     */
    private String callDoubaoAPI(String imageBase64, String prompt, int width, int height) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpPost httpPost = new HttpPost(apiUrl);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + apiKey);

            // 构建请求体（传入宽高）
            String requestBody = buildRequestBody(imageBase64, prompt, width, height);
            httpPost.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            log.info("发送换色请求到豆包API，请求体长度：{}", requestBody.length());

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
     * 调用豆包API（双图 - 用于贴图，传入宽高参数）
     */
    private String callDoubaoAPIWithTexture(String originalImageBase64, String textureImageBase64, String prompt, int width, int height) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpPost httpPost = new HttpPost(apiUrl);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + apiKey);

            // 构建双图请求体（传入宽高）
            String requestBody = buildRequestBodyWithTexture(originalImageBase64, textureImageBase64, prompt, width, height);
            httpPost.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            log.info("发送贴图请求到豆包API，请求体长度：{}", requestBody.length());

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
     * 构建请求体（单图，动态尺寸）
     */
    private String buildRequestBody(String imageBase64, String prompt, int width, int height) throws Exception {
        // 替换双引号避免JSON格式错误
        String escapedPrompt = prompt.replace("\"", "\\\"").replace("\n", "");
        String requestJson = String.format("""
            {
                "model": "%s",
                "prompt": "%s",
                "image": ["data:image/jpeg;base64,%s"],
                "response_format": "b64_json",
                "size": "%dx%d",
                "watermark": false
            }
            """, model, escapedPrompt, imageBase64, width, height);

        log.debug("单图请求体：{}", requestJson);
        return requestJson;
    }

    /**
     * 构建请求体（双图 - 用于贴图，动态尺寸）
     */
    private String buildRequestBodyWithTexture(String originalImageBase64, String textureImageBase64, String prompt, int width, int height) throws Exception {
        // 替换双引号避免JSON格式错误
        String escapedPrompt = prompt.replace("\"", "\\\"").replace("\n", "");
        String requestJson = String.format("""
            {
                "model": "%s",
                "prompt": "%s",
                "image": ["data:image/jpeg;base64,%s", "data:image/jpeg;base64,%s"],
                "response_format": "b64_json",
                "size": "%dx%d",
                "watermark": false
            }
            """, model, escapedPrompt, originalImageBase64, textureImageBase64, width, height);

        log.debug("双图请求体：{}", requestJson);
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
            String errorType = rootNode.get("error").get("type").asText("unknown");
            throw new RuntimeException("豆包API返回错误[" + errorType + "]: " + errorMsg);
        }

        // 提取图片数据 - 图像生成API格式
        JsonNode dataNode = rootNode.get("data");
        if (dataNode == null || dataNode.size() == 0) {
            log.error("豆包API响应中无data字段，响应体：{}", responseBody);
            throw new RuntimeException("豆包API响应中没有data字段");
        }

        // 获取第一张图片的b64_json
        JsonNode firstImage = dataNode.get(0);
        if (firstImage.has("b64_json")) {
            String base64Data = firstImage.get("b64_json").asText();
            log.info("成功提取图片Base64数据，长度：{}", base64Data.length());
            return base64Data;
        }

        // 如果是URL格式
        if (firstImage.has("url")) {
            String imageUrl = firstImage.get("url").asText();
            log.info("豆包返回图片URL: {}", imageUrl);
            return downloadImageToBase64(imageUrl);
        }

        log.error("无法从豆包响应中提取图片数据，响应体：{}", responseBody);
        throw new RuntimeException("豆包API响应格式不符合预期，未找到b64_json或url字段");
    }

    /**
     * 下载图片URL并转为Base64
     */
    private String downloadImageToBase64(String imageUrl) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(imageUrl);
            CloseableHttpResponse response = httpClient.execute(httpGet);
            try {
                byte[] imageBytes = EntityUtils.toByteArray(response.getEntity());
                String base64Data = Base64.getEncoder().encodeToString(imageBytes);
                log.info("成功下载图片并转为Base64，数据长度：{}", base64Data.length());
                return base64Data;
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
        // 验证图片数据有效性
        try (ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes)) {
            if (ImageIO.read(bais) == null) {
                throw new RuntimeException("Base64数据不是有效的图片格式");
            }
        }

        File tempFile = File.createTempFile("doubao_result_", ".png");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(imageBytes);
        }

        log.info("豆包结果图片已保存到临时文件，路径：{}，文件大小：{}字节",
                tempFile.getAbsolutePath(), tempFile.length());
        return tempFile;
    }
}