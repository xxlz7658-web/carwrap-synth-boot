package com.cwsynth.carwrapsynthboot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 车辆换色服务
 * 使用百度AI车辆分割 + 通义万相局部重绘实现精确换色
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CarRecolorService {

    @Value("${ai.dashscope.key}")
    private String apiKey;

    @Value("${ai.dashscope.url}")
    private String apiUrl;

    private final AliyunVisionService aliyunVisionService;
    private final MinioService minioService;
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * 车辆换色
     *
     * @param imageFile 车辆图片文件
     * @param colorPrompt 颜色描述（如：哑光战斗灰、珍珠白、宝石蓝等）
     * @return 换色后的图片URL
     */
    @SneakyThrows
    public String recolor(File imageFile, String colorPrompt) {
        log.info("开始车辆换色，颜色: {}, 文件: {}", colorPrompt, imageFile.getName());

        // 1. 读取图片
        byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
        log.info("图片大小: {} bytes", imageBytes.length);

        // 2. 上传图片到MinIO获取公开URL
        log.info("上传图片到MinIO...");
        String uploadedImageUrl = minioService.uploadImage(imageBytes, "image/jpeg");

        // 3. 调用阿里云视觉智能进行通用分割，获取mask
        log.info("调用阿里云通用分割...");
        String maskBase64 = aliyunVisionService.segmentVehicle(uploadedImageUrl);

        // 4. 准备图片数据URI
        String baseImageDataUri = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(imageBytes);
        String maskImageDataUri = "data:image/png;base64," + maskBase64;

        // 5. 创建异步任务并获取结果
        String resultUrl = createRecolorTask(baseImageDataUri, maskImageDataUri, colorPrompt);

        // 注意：不立即删除MinIO中的文件，因为阿里云API可能需要一段时间来访问
        // 可以考虑使用定时任务清理过期文件，或者保留文件供后续使用
        log.info("车辆换色完成，MinIO临时文件保留: {}", uploadedImageUrl);

        return resultUrl;
    }

    /**
     * 创建换色任务并轮询结果
     */
    private String createRecolorTask(String baseImageDataUri, String maskImageDataUri, String colorPrompt) throws IOException {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(apiUrl);
            post.setHeader("Authorization", "Bearer " + apiKey);
            post.setHeader("X-DashScope-Async", "enable");
            post.setHeader("Content-Type", "application/json");

            // 构建请求体 - 使用description_edit_with_mask
            String requestBody = mapper.writeValueAsString(
                Map.of(
                    "model", "wanx2.1-imageedit",
                    "input", Map.of(
                        "function", "description_edit_with_mask",
                        "prompt", buildColorPrompt(colorPrompt),
                        "base_image_url", baseImageDataUri,
                        "mask_image_url", maskImageDataUri
                    ),
                    "parameters", Map.of("n", 1)
                )
            );

            log.debug("请求体: {}", requestBody);
            post.setEntity(new StringEntity(requestBody));

            // 发送请求并获取任务ID
            String response;
            try (var httpResponse = client.execute(post)) {
                response = new String(httpResponse.getEntity().getContent().readAllBytes());
            }
            log.debug("创建任务响应: {}", response);

            JsonNode responseNode = mapper.readTree(response);
            String taskId = responseNode.path("output").path("task_id").asText();

            if (taskId == null || taskId.isEmpty()) {
                String errorMsg = responseNode.path("message").asText("未知错误");
                log.error("创建任务失败: {}", errorMsg);
                throw new RuntimeException("创建换色任务失败: " + errorMsg);
            }

            log.info("异步任务已创建，任务ID: {}", taskId);

            // 6. 轮询任务结果
            return pollTaskResult(client, taskId);
        }
    }

    /**
     * 构建换色提示词
     * 参考官方文档：描述期望的最终结果，而不是描述动作
     */
    private String buildColorPrompt(String colorPrompt) {
        // 根据官方文档建议：描述期望的图像内容
        return String.format("一辆%s的汽车，车漆光滑有光泽", colorPrompt);
    }

    /**
     * 轮询任务结果
     */
    @SneakyThrows
    private String pollTaskResult(CloseableHttpClient client, String taskId) {
        String taskQueryUrl = "https://dashscope.aliyuncs.com/api/v1/tasks/" + taskId;
        int maxRetries = 60; // 最多轮询60次（2分钟）
        int retryCount = 0;

        while (retryCount < maxRetries) {
            TimeUnit.SECONDS.sleep(2);
            retryCount++;

            HttpGet get = new HttpGet(taskQueryUrl);
            get.setHeader("Authorization", "Bearer " + apiKey);

            // 使用try-with-resources确保response被正确关闭
            String response;
            try (var httpResponse = client.execute(get)) {
                response = new String(httpResponse.getEntity().getContent().readAllBytes());
            }

            log.debug("查询任务响应 (第{}次): {}", retryCount, response);

            JsonNode responseNode = mapper.readTree(response);
            JsonNode output = responseNode.path("output");
            String status = output.path("task_status").asText();

            log.info("任务状态: {} (第{}次查询)", status, retryCount);

            if ("SUCCEEDED".equals(status)) {
                String resultUrl = output.path("results").get(0).path("url").asText();
                log.info("换色成功！结果图片URL: {}", resultUrl);
                return resultUrl;
            }

            if ("FAILED".equals(status)) {
                String errorMsg = output.path("message").asText("任务执行失败");
                log.error("任务失败: {}", errorMsg);
                throw new RuntimeException("换色任务失败: " + errorMsg);
            }

            // PENDING 或 RUNNING 状态，继续轮询
        }

        log.error("任务超时，已轮询{}次", retryCount);
        throw new RuntimeException("换色任务超时，请稍后重试");
    }

    /**
     * 从字节数组进行换色
     */
    @SneakyThrows
    public String recolorFromBytes(byte[] imageBytes, String colorPrompt) {
        // 创建临时文件
        File tempFile = File.createTempFile("car_", ".jpg");
        try {
            Files.write(tempFile.toPath(), imageBytes);
            return recolor(tempFile, colorPrompt);
        } finally {
            tempFile.delete();
        }
    }
}

