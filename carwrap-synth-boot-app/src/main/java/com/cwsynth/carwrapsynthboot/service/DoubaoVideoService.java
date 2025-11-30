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

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 豆包AI视频生成服务
 * 调用豆包视频生成API，基于图片+提示词生成视频
 */
@Slf4j
@Service
public class DoubaoVideoService {

    @Value("${doubao.api-key}")
    private String apiKey;

    @Value("${doubao.video-api-url:https://ark.cn-beijing.volces.com/api/v3/contents/generations/tasks}")
    private String videoApiUrl;

    @Value("${doubao.video-model:doubao-seaweed-241128}")
    private String videoModel;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MinioService minioService;

    public DoubaoVideoService(MinioService minioService) {
        this.minioService = minioService;
    }

    /**
     * 提交视频生成任务
     *
     * @param imageFile  输入图片文件
     * @param prompt     视频生成提示词
     * @param resolution 分辨率（720p/1080p）
     * @param duration   时长（秒）
     * @return 任务ID
     */
    public String submitVideoTask(File imageFile, String prompt, String resolution, Integer duration) {
        try {
            log.info("提交视频生成任务，提示词: {}，分辨率: {}，时长: {}秒", prompt, resolution, duration);

            // 读取图片并转为Base64
            byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
            String imageBase64 = Base64.getEncoder().encodeToString(imageBytes);

            // 构建请求
            Map<String, Object> requestMap = new HashMap<>();
            requestMap.put("model", videoModel);

            // 构建content
            Map<String, Object> contentMap = new HashMap<>();
            contentMap.put("image", "data:image/jpeg;base64," + imageBase64);
            contentMap.put("text", prompt);
            requestMap.put("content", contentMap);

            // 视频参数
            Map<String, Object> videoParams = new HashMap<>();
            videoParams.put("resolution", convertResolution(resolution));
            videoParams.put("duration", duration != null ? duration : 5);
            requestMap.put("video_gen_params", videoParams);

            String requestBody = objectMapper.writeValueAsString(requestMap);

            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpPost httpPost = new HttpPost(videoApiUrl);
                httpPost.setHeader("Content-Type", "application/json");
                httpPost.setHeader("Authorization", "Bearer " + apiKey);
                httpPost.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

                log.info("发送视频生成请求到豆包API");

                CloseableHttpResponse response = httpClient.execute(httpPost);
                try {
                    int statusCode = response.getCode();
                    String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

                    log.info("豆包视频API响应状态码: {}", statusCode);

                    if (statusCode != 200) {
                        log.error("豆包视频API请求失败，状态码: {}, 响应: {}", statusCode, responseBody);
                        throw new RuntimeException("豆包视频API请求失败: " + statusCode);
                    }

                    // 解析任务ID
                    JsonNode rootNode = objectMapper.readTree(responseBody);
                    if (rootNode.has("error")) {
                        String errorMsg = rootNode.get("error").get("message").asText();
                        throw new RuntimeException("豆包视频API返回错误: " + errorMsg);
                    }

                    String taskId = rootNode.get("id").asText();
                    log.info("视频生成任务提交成功，任务ID: {}", taskId);
                    return taskId;

                } finally {
                    response.close();
                }
            }

        } catch (Exception e) {
            log.error("提交视频生成任务失败", e);
            throw new RuntimeException("提交视频生成任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 查询视频生成任务状态
     *
     * @param taskId 任务ID
     * @return 任务状态信息
     */
    public VideoTaskResult queryTaskStatus(String taskId) {
        try {
            log.info("查询视频生成任务状态，任务ID: {}", taskId);

            String queryUrl = videoApiUrl + "/" + taskId;

            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpGet httpGet = new HttpGet(queryUrl);
                httpGet.setHeader("Authorization", "Bearer " + apiKey);

                CloseableHttpResponse response = httpClient.execute(httpGet);
                try {
                    int statusCode = response.getCode();
                    String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

                    log.info("任务查询响应状态码: {}", statusCode);

                    if (statusCode != 200) {
                        log.error("查询任务失败，状态码: {}, 响应: {}", statusCode, responseBody);
                        throw new RuntimeException("查询视频任务失败: " + statusCode);
                    }

                    return parseTaskResult(responseBody);

                } finally {
                    response.close();
                }
            }

        } catch (Exception e) {
            log.error("查询视频任务状态失败", e);
            throw new RuntimeException("查询视频任务状态失败: " + e.getMessage(), e);
        }
    }

    /**
     * 解析任务结果
     */
    private VideoTaskResult parseTaskResult(String responseBody) throws Exception {
        JsonNode rootNode = objectMapper.readTree(responseBody);

        VideoTaskResult result = new VideoTaskResult();
        result.setTaskId(rootNode.get("id").asText());
        result.setStatus(rootNode.get("status").asText());

        if (rootNode.has("error") && !rootNode.get("error").isNull()) {
            result.setErrorMessage(rootNode.get("error").get("message").asText());
        }

        // 检查任务是否完成
        if ("succeeded".equals(result.getStatus())) {
            JsonNode contentNode = rootNode.get("content");
            if (contentNode != null && contentNode.has("video_url")) {
                result.setVideoUrl(contentNode.get("video_url").asText());
            }
            if (contentNode != null && contentNode.has("cover_image_url")) {
                result.setCoverImageUrl(contentNode.get("cover_image_url").asText());
            }
        }

        log.info("任务状态: {}, 视频URL: {}", result.getStatus(), result.getVideoUrl());
        return result;
    }

    /**
     * 下载视频并上传到MinIO
     *
     * @param videoUrl 原始视频URL
     * @return MinIO中的视频URL
     */
    public String downloadAndUploadVideo(String videoUrl) {
        try {
            log.info("开始下载视频: {}", videoUrl);

            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpGet httpGet = new HttpGet(videoUrl);
                CloseableHttpResponse response = httpClient.execute(httpGet);
                try {
                    byte[] videoBytes = EntityUtils.toByteArray(response.getEntity());

                    // 保存为临时文件
                    File tempFile = File.createTempFile("video_", ".mp4");
                    Files.write(tempFile.toPath(), videoBytes);

                    // 上传到MinIO
                    String objectName = "videos/" + System.currentTimeMillis() + ".mp4";
                    String resultUrl = minioService.uploadFile(tempFile, objectName);

                    // 清理临时文件
                    if (!tempFile.delete()) {
                        log.warn("视频临时文件清理失败: {}", tempFile.getAbsolutePath());
                    }

                    log.info("视频上传成功: {}", resultUrl);
                    return resultUrl;

                } finally {
                    response.close();
                }
            }

        } catch (Exception e) {
            log.error("下载并上传视频失败", e);
            throw new RuntimeException("下载并上传视频失败: " + e.getMessage(), e);
        }
    }

    /**
     * 转换分辨率格式
     */
    private String convertResolution(String resolution) {
        if ("1080p".equalsIgnoreCase(resolution)) {
            return "1080p";
        }
        return "720p"; // 默认720p
    }

    /**
     * 视频任务结果
     */
    public static class VideoTaskResult {
        private String taskId;
        private String status;
        private String videoUrl;
        private String coverImageUrl;
        private String errorMessage;

        // Getters and Setters
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getVideoUrl() { return videoUrl; }
        public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

        public String getCoverImageUrl() { return coverImageUrl; }
        public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }

        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

        public boolean isCompleted() {
            return "succeeded".equals(status) || "failed".equals(status);
        }

        public boolean isSucceeded() {
            return "succeeded".equals(status);
        }
    }
}

