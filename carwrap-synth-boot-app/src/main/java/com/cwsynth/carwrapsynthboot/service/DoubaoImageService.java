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
 * 优化版：仅贴附纯图案（无纹理），精准控制图案贴附范围和背景锁定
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
     */
    public String generateRecoloredImage(File originalImageFile, String targetColor) {
        try {
            log.info("开始调用豆包API生成换色图片，目标颜色: {}", targetColor);

            byte[] imageBytes = Files.readAllBytes(originalImageFile.toPath());
            String originalImageBase64 = Base64.getEncoder().encodeToString(imageBytes);

            BufferedImage originalImage = ImageIO.read(originalImageFile);
            int width = originalImage.getWidth();
            int height = originalImage.getHeight();
            log.info("获取原图尺寸：{}×{}像素", width, height);

            String prompt = buildRecolorPrompt(targetColor, width, height);
            String resultImageBase64 = callDoubaoAPI(originalImageBase64, prompt, width, height);

            if (resultImageBase64 == null || resultImageBase64.isEmpty()) {
                throw new RuntimeException("豆包API未返回图片数据");
            }

            File resultFile = saveBase64ToFile(resultImageBase64);
            String objectName = "doubao_recolor/" + System.currentTimeMillis() + ".png";
            String resultUrl = minioService.uploadFile(resultFile, objectName);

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
     * 核心优化：仅贴附纯图案（无任何纹理），精准控制贴附范围
     * @param textureCoverRange 图案覆盖范围（如"全车车身"/"引擎盖+车门"/"仅车门"）
     * 注：保留原参数名textureCoverRange避免调用方修改，内部实际为图案逻辑
     */
    public String generateTexturedImage(File originalImageFile, File textureImageFile, String targetColor, String textureCoverRange) {
        try {
            log.info("开始调用豆包API生成车衣贴图案，颜色: {}，覆盖范围: {}", targetColor, textureCoverRange);

            // 1. 读取并校验原图和图案图
            byte[] originalBytes = Files.readAllBytes(originalImageFile.toPath());
            String originalImageBase64 = Base64.getEncoder().encodeToString(originalBytes);

            // 校验图案图有效性（保留原方法名，内部逻辑适配图案）
            validateTextureImage(textureImageFile);
            byte[] textureBytes = Files.readAllBytes(textureImageFile.toPath());
            String textureImageBase64 = Base64.getEncoder().encodeToString(textureBytes);

            BufferedImage originalImage = ImageIO.read(originalImageFile);
            int width = originalImage.getWidth();
            int height = originalImage.getHeight();
            log.info("获取原图尺寸：{}×{}像素", width, height);

            // 2. 构建纯图案贴附的提示词（核心优化：无纹理、仅图案）
            String prompt = buildPatternPrompt(targetColor, width, height, textureCoverRange);
            String resultImageBase64 = callDoubaoAPIWithTexture(originalImageBase64, textureImageBase64, prompt, width, height);

            if (resultImageBase64 == null || resultImageBase64.isEmpty()) {
                throw new RuntimeException("豆包API未返回图片数据");
            }

            // 3. 保存并上传
            File resultFile = saveBase64ToFile(resultImageBase64);
            String objectName = "doubao_pattern/" + System.currentTimeMillis() + ".png"; // 改为pattern目录更语义化
            String resultUrl = minioService.uploadFile(resultFile, objectName);

            if (!resultFile.delete()) {
                log.warn("临时文件清理失败，文件路径：{}", resultFile.getAbsolutePath());
            }

            log.info("豆包车衣贴图案完成，结果URL: {}", resultUrl);
            return resultUrl;

        } catch (Exception e) {
            log.error("豆包车衣贴图案失败", e);
            throw new RuntimeException("豆包车衣贴图案失败: " + e.getMessage(), e);
        }
    }

    /**
     * 校验图案图有效性（保留原方法名，适配图案校验逻辑）
     */
    private void validateTextureImage(File textureImageFile) throws Exception {
        BufferedImage patternImage = ImageIO.read(textureImageFile);
        if (patternImage == null) {
            throw new RuntimeException("图案图不是有效的图片文件");
        }
        int patWidth = patternImage.getWidth();
        int patHeight = patternImage.getHeight();
        // 限制图案图最小尺寸（避免过小导致模糊）
        if (patWidth < 100 || patHeight < 100) {
            log.warn("图案图尺寸过小（{}×{}），可能导致贴附效果模糊", patWidth, patHeight);
        }
        log.info("读取图案图尺寸：{}×{}像素", patWidth, patHeight);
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
                getColorHint(targetColor)
        );
    }

    /**
     * 核心优化：构建纯图案贴附的提示词（无任何纹理，强制背景锁定）
     */
    private String buildPatternPrompt(String targetColor, int width, int height, String patternCoverRange) {
        // 颜色融合逻辑：若指定目标颜色，图案叠加颜色；否则保留图案原色
        String colorHint = (targetColor != null && !targetColor.isEmpty())
                ? String.format("图案叠加%s的色调，保留图案细节的同时统一车身整体颜色，颜色融合自然无断层，不添加任何纹理。", targetColor)
                : "保留图案的原始色调，仅贴附图案轮廓和内容，不添加任何材质纹理、肌理效果。";

        // 覆盖范围默认值
        String coverRange = (patternCoverRange == null || patternCoverRange.isEmpty()) ? "全车车身" : patternCoverRange;

        return String.format(
                "将第二张图片中的独立纯图案精准贴附在第一张图片中车辆的%s区域，必须严格遵守以下规则：" +
                        "1. 仅贴附图案的轮廓和视觉内容，**不添加任何材质纹理、磨砂、金属肌理、碳纤维质感等额外效果**，仅保留图案本身；" +
                        "2. 图案跟随车身曲面和弧度自然变形，模拟真实车衣贴附效果，无拉伸、无错位、无模糊，按车身比例等比缩放；" +
                        "3. 图案仅覆盖车身漆面区域，**不延伸到车窗、轮胎、车灯、车牌等非车身部位**，非车身区域完全保留原图样式；" +
                        "4. **背景必须与原图完全一致，不做任何修改、不添加任何图案、不改变背景的颜色和细节**，背景中无任何图案溢出；" +
                        "5. 严格1:1保留车辆的原始外形、车身线条、轮毂样式及所有细节，不改变车辆比例，不增减任何部件；" +
                        "6. 图片尺寸强制为%d×%d像素，与原图完全一致，不拉伸、不裁剪、不变形。" +
                        "%s",
                coverRange,
                width,
                height,
                colorHint
        );
    }

    /**
     * 根据颜色描述获取车漆光泽提示（无纹理，仅基础光泽）
     */
    private String getColorHint(String color) {
        if (color.contains("哑光") || color.contains("磨砂")) {
            return "车身表面呈现哑光基础光泽，无任何额外纹理，减少高光反射，无镜面效果。";
        } else if (color.contains("金属") || color.contains("珠光")) {
            return "车身表面呈现基础金属珠光光泽，无任何额外纹理，仅细微颗粒反光，光泽自然。";
        } else if (color.contains("亮") || color.contains("高光")) {
            return "车身表面呈现高光亮面基础光泽，无任何额外纹理，有明显环境反射，镜面质感强烈。";
        }
        return "保留原厂车漆的自然基础光泽，无任何额外纹理，高光和阴影过渡符合原车曲面。";
    }

    /**
     * 调用豆包API（单图，传入宽高参数）
     */
    private String callDoubaoAPI(String imageBase64, String prompt, int width, int height) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpPost httpPost = new HttpPost(apiUrl);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + apiKey);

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
     * 调用豆包API（双图 - 用于贴图案，传入宽高参数）
     */
    private String callDoubaoAPIWithTexture(String originalImageBase64, String textureImageBase64, String prompt, int width, int height) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpPost httpPost = new HttpPost(apiUrl);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + apiKey);

            String requestBody = buildRequestBodyWithTexture(originalImageBase64, textureImageBase64, prompt, width, height);
            httpPost.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            log.info("发送贴图案请求到豆包API，请求体长度：{}", requestBody.length());

            CloseableHttpResponse response = httpClient.execute(httpPost);
            try {
                int statusCode = response.getCode();
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

                log.info("豆包API响应状态码: {}", statusCode);

                if (statusCode != 200) {
                    log.error("豆包API请求失败，状态码: {}, 响应: {}", statusCode, responseBody);
                    throw new RuntimeException("豆包API请求失败: " + statusCode);
                }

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
     * 构建请求体（双图 - 用于贴图案，动态尺寸）
     */
    private String buildRequestBodyWithTexture(String originalImageBase64, String textureImageBase64, String prompt, int width, int height) throws Exception {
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

        if (rootNode.has("error")) {
            String errorMsg = rootNode.get("error").get("message").asText();
            String errorType = rootNode.get("error").get("type").asText("unknown");
            throw new RuntimeException("豆包API返回错误[" + errorType + "]: " + errorMsg);
        }

        JsonNode dataNode = rootNode.get("data");
        if (dataNode == null || dataNode.size() == 0) {
            log.error("豆包API响应中无data字段，响应体：{}", responseBody);
            throw new RuntimeException("豆包API响应中没有data字段");
        }

        JsonNode firstImage = dataNode.get(0);
        if (firstImage.has("b64_json")) {
            String base64Data = firstImage.get("b64_json").asText();
            log.info("成功提取图片Base64数据，长度：{}", base64Data.length());
            return base64Data;
        }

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
     * 将Base64保存为文件（增加图案有效性校验）
     */
    private File saveBase64ToFile(String base64Data) throws Exception {
        byte[] imageBytes = Base64.getDecoder().decode(base64Data);
        try (ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes)) {
            if (ImageIO.read(bais) == null) {
                throw new RuntimeException("Base64数据不是有效的图片格式，无法生成图案图片");
            }
        }

        File tempFile = File.createTempFile("doubao_pattern_", ".png");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(imageBytes);
        }

        log.info("豆包贴图案结果图片已保存到临时文件，路径：{}，文件大小：{}字节",
                tempFile.getAbsolutePath(), tempFile.length());
        return tempFile;
    }
}