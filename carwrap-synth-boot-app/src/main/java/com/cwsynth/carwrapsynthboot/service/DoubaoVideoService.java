package com.cwsynth.carwrapsynthboot.service;

import com.volcengine.ark.runtime.model.content.generation.CreateContentGenerationTaskRequest;
import com.volcengine.ark.runtime.model.content.generation.CreateContentGenerationTaskRequest.Content;
import com.volcengine.ark.runtime.model.content.generation.CreateContentGenerationTaskResult;
import com.volcengine.ark.runtime.model.content.generation.GetContentGenerationTaskRequest;
import com.volcengine.ark.runtime.model.content.generation.GetContentGenerationTaskResponse;
import com.volcengine.ark.runtime.service.ArkService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 豆包AI视频生成服务
 * 使用豆包官方SDK调用视频生成API，基于图片+提示词生成视频
 */
@Slf4j
@Service
public class DoubaoVideoService {

    @Value("${doubao.api-key}")
    private String apiKey;

    @Value("${doubao.video-model:doubao-seedance-1-0-pro-250528}")
    private String videoModel;

    private final MinioService minioService;
    private ArkService arkService;

    public DoubaoVideoService(MinioService minioService) {
        this.minioService = minioService;
    }

    /**
     * 初始化ArkService（延迟初始化，确保apiKey已被注入）
     */
    private synchronized void ensureArkServiceInitialized() {
        if (this.arkService == null) {
            log.info("初始化ArkService");
            if (apiKey == null || apiKey.isEmpty()) {
                throw new RuntimeException("豆包API密钥未配置，请检查DOUBAO_API_KEY环境变量或配置文件");
            }
            ConnectionPool connectionPool = new ConnectionPool(5, 1, TimeUnit.SECONDS);
            Dispatcher dispatcher = new Dispatcher();
            this.arkService = ArkService.builder()
                    .dispatcher(dispatcher)
                    .connectionPool(connectionPool)
                    .apiKey(apiKey)
                    .build();
        }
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

            // 确保ArkService已初始化
            ensureArkServiceInitialized();

            // 读取图片为Base64
            byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
            String imageBase64 = new String(org.apache.commons.codec.binary.Base64.encodeBase64(imageBytes), StandardCharsets.UTF_8);

            // 构建提示词（按豆包要求增加参数）
            String finalPrompt = buildPrompt(prompt, resolution, duration);

            // 构建内容列表
            List<Content> contents = new ArrayList<>();
            // 提示词
            contents.add(Content.builder()
                    .type("text")
                    .text(finalPrompt)
                    .build());
            // 首帧图片
            contents.add(Content.builder()
                    .type("image_url")
                    .imageUrl(CreateContentGenerationTaskRequest.ImageUrl.builder()
                            .url("data:image/jpeg;base64," + imageBase64)
                            .build())
                    .build());

            // 创建请求
            CreateContentGenerationTaskRequest request = CreateContentGenerationTaskRequest.builder()
                    .model(videoModel)
                    .content(contents)
                    .build();

            log.info("发送视频生成请求到豆包API, 模型: {}", videoModel);

            // 提交任务
            CreateContentGenerationTaskResult result = arkService.createContentGenerationTask(request);
            String taskId = result.getId();

            log.info("视频生成任务提交成功，任务ID: {}", taskId);
            return taskId;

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

            // 确保ArkService已初始化
            ensureArkServiceInitialized();

            // 构建查询请求
            GetContentGenerationTaskRequest request = GetContentGenerationTaskRequest.builder()
                    .taskId(taskId)
                    .build();

            // 查询任务状态
            GetContentGenerationTaskResponse response = arkService.getContentGenerationTask(request);

            // 解析为VideoTaskResult
            VideoTaskResult result = new VideoTaskResult();
            result.setTaskId(response.getId());
            result.setStatus(response.getStatus());

            log.info("任务查询完成，任务ID: {}, 状态: {}", taskId, response.getStatus());

            // 如果成功，轮询视频URL和缩略图URL
            if ("succeeded".equalsIgnoreCase(response.getStatus())) {
                if (response.getContent() != null) {
                    result.setVideoUrl(response.getContent().getVideoUrl());
                }
            } else if ("failed".equalsIgnoreCase(response.getStatus())) {
                result.setErrorMessage(response.getError() != null ? response.getError().getMessage() : "不明失败原因");
            }

            return result;

        } catch (Exception e) {
            log.error("查询视频任务状态失败", e);
            throw new RuntimeException("查询视频任务状态失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建提示词（按豆包要求增加参数）
     */
    private String buildPrompt(String prompt, String resolution, Integer duration) {
        StringBuilder sb = new StringBuilder(prompt);
        sb.append("  --resolution ").append(resolution != null ? resolution : "1080p");
        sb.append("  --duration ").append(duration != null ? duration : 5);
        sb.append("  --camerafixed false");
        // 去掉水印：watermark false
        sb.append("  --watermark false");
        return sb.toString();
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

            okhttp3.OkHttpClient httpClient = new okhttp3.OkHttpClient();
            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(videoUrl)
                    .build();

            okhttp3.Response response = httpClient.newCall(request).execute();
            try {
                if (!response.isSuccessful()) {
                    throw new RuntimeException("下载视频失败，状态码: " + response.code());
                }

                byte[] videoBytes = response.body().bytes();

                // 保存为临时文件
                File tempFile = File.createTempFile("video_", ".mp4");
                Files.write(tempFile.toPath(), videoBytes);

                // 上传到MinIO（指定为video/mp4以便在线预览）
                String objectName = "videos/" + System.currentTimeMillis() + ".mp4";
                String resultUrl = minioService.uploadFile(tempFile, objectName, "video/mp4");

                // 清理临时文件
                if (!tempFile.delete()) {
                    log.warn("视频临时文件清理失败: {}", tempFile.getAbsolutePath());
                }

                log.info("视频上传成功: {}", resultUrl);
                return resultUrl;
            } finally {
                response.close();
            }

        } catch (Exception e) {
            log.error("下载并上传视频失败", e);
            throw new RuntimeException("下载并上传视频失败: " + e.getMessage(), e);
        }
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
