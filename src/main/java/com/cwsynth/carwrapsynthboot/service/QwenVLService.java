package com.cwsynth.carwrapsynthboot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * 通义千问VL服务 - 图像理解
 * 用于识别车辆颜色
 */
@Slf4j
@Service
public class QwenVLService {

    @Value("${ai.dashscope.key}")
    private String apiKey;

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * 识别车辆颜色
     *
     * @param imageFile 车辆图片文件
     * @return 车辆颜色描述（如："黄色"、"红色"等）
     */
    public String detectVehicleColor(File imageFile) throws IOException {
        log.info("开始识别车辆颜色，文件: {}", imageFile.getName());

        // 1. 将图片转换为Base64
        String base64Image = encodeImageToBase64(imageFile);

        // 2. 构建请求
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost("https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions");
            post.setHeader("Content-Type", "application/json");
            post.setHeader("Authorization", "Bearer " + apiKey);

            // 构建请求体
            String requestBody = mapper.writeValueAsString(
                Map.of(
                    "model", "qwen-vl-max-latest",
                    "messages", List.of(
                        Map.of(
                            "role", "system",
                            "content", List.of(
                                Map.of("type", "text", "text", "You are a helpful assistant.")
                            )
                        ),
                        Map.of(
                            "role", "user",
                            "content", List.of(
                                Map.of(
                                    "type", "image_url",
                                    "image_url", Map.of(
                                        "url", "data:image/jpeg;base64," + base64Image
                                    )
                                ),
                                Map.of(
                                    "type", "text",
                                    "text", "请识别这辆车的主要颜色，只需要回答颜色名称，如：红色、蓝色、黄色、白色、黑色、银色、金色等。不要回答其他内容。"
                                )
                            )
                        )
                    )
                )
            );

            log.debug("请求体: {}", requestBody);
            post.setEntity(new StringEntity(requestBody));

            // 3. 发送请求并解析响应
            String response;
            try (var httpResponse = client.execute(post)) {
                response = new String(httpResponse.getEntity().getContent().readAllBytes());
            }

            log.debug("响应: {}", response);

            // 4. 提取颜色信息
            JsonNode responseNode = mapper.readTree(response);
            String colorDescription = responseNode
                .path("choices")
                .get(0)
                .path("message")
                .path("content")
                .asText();

            log.info("识别到的车辆颜色: {}", colorDescription);
            return colorDescription.trim();
        }
    }

    /**
     * 将图片文件转换为Base64编码
     */
    private String encodeImageToBase64(File imageFile) throws IOException {
        try (FileInputStream fis = new FileInputStream(imageFile)) {
            byte[] imageBytes = fis.readAllBytes();
            return Base64.getEncoder().encodeToString(imageBytes);
        }
    }
}

