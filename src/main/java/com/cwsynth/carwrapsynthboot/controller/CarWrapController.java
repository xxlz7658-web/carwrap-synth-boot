package com.cwsynth.carwrapsynthboot.controller;

import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesis;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisParam;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisResult;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.cwsynth.carwrapsynthboot.service.AliyunVisionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 车衣换色控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/carwrap")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CarWrapController {

    @Value("${aliyun.bailian.api-key}")
    private String apiKey;

    private final AliyunVisionService aliyunVisionService;

    /**
     * 上传图片并换色
     *
     * @param image 车辆图片
     * @param color 目标颜色
     * @return 处理后的图片URL
     */
    @PostMapping("/change-color")
    public ResponseEntity<Map<String, Object>> changeColor(
            @RequestParam("image") MultipartFile image,
            @RequestParam("color") String color) {

        Map<String, Object> response = new HashMap<>();

        try {
            // 1. 保存上传的图片到临时目录
            String originalFilename = image.getOriginalFilename();
            String extension = originalFilename != null ?
                    originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;

            // 使用绝对路径,确保目录存在
            Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            Path filePath = uploadDir.resolve(filename);
            Files.copy(image.getInputStream(), filePath);

            log.info("图片已保存: {}", filePath.toAbsolutePath());

            // 2. 调用阿里云视觉智能API进行车辆分割,获取mask
            log.info("开始调用阿里云车辆分割...");
            String maskBase64 = aliyunVisionService.segmentVehicleFromFile(filePath);

            // 保存mask图像到临时文件
            String maskFilename = "mask_" + filename.replace(extension, ".png");
            Path maskPath = uploadDir.resolve(maskFilename);
            byte[] maskBytes = java.util.Base64.getDecoder().decode(maskBase64);
            Files.write(maskPath, maskBytes);
            log.info("Mask图像已保存: {}", maskPath.toAbsolutePath());

            // 3. 调用通义万相API进行局部重绘(只改变车辆区域颜色)
            ImageSynthesis imageSynthesis = new ImageSynthesis();

            // 构建提示词 - 描述期望的结果
            String prompt = buildMaskEditPrompt(color);
            log.info("使用提示词: {}", prompt);

            // 使用图像编辑功能 - 局部重绘
            ImageSynthesisParam param = ImageSynthesisParam.builder()
                    .apiKey(apiKey)
                    .model("wanx2.1-imageedit")
                    .function(ImageSynthesis.ImageEditFunction.DESCRIPTION_EDIT_WITH_MASK)
                    .prompt(prompt)
                    .baseImageUrl("file://" + filePath.toAbsolutePath().toString())
                    .maskImageUrl("file://" + maskPath.toAbsolutePath().toString())
                    .size("1024*1024")
                    .n(1)
                    .build();

            // 调用API（同步调用）
            log.info("开始调用通义万相局部重绘...");
            ImageSynthesisResult result = imageSynthesis.call(param);

            // 3. 获取生成的图片URL
            String processedImageUrl = result.getOutput().getResults().get(0).get("url");

            response.put("success", true);
            response.put("originalImage", "/uploads/" + filename);
            response.put("processedImage", processedImageUrl);
            response.put("color", color);
            response.put("message", "车衣换色成功");

            log.info("换色成功，生成图片: {}", processedImageUrl);

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            log.error("文件保存失败", e);
            response.put("success", false);
            response.put("message", "文件保存失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);

        } catch (ApiException | NoApiKeyException e) {
            log.error("API调用失败", e);
            response.put("success", false);
            response.put("message", "AI处理失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        } catch (Exception e) {
            log.error("未知错误", e);
            response.put("success", false);
            response.put("message", "处理失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 根据颜色生成局部重绘的提示词
     * 描述期望的最终结果
     */
    private String buildMaskEditPrompt(String color) {
        // 颜色映射 - 提供详细的车辆描述
        Map<String, String> colorDescriptions = Map.of(
            "红色", "鲜艳的红色车身",
            "蓝色", "深蓝色车身",
            "白色", "珍珠白色车身",
            "黑色", "亮黑色车身",
            "银色", "金属银色车身",
            "金色", "香槟金色车身"
        );

        String colorDesc = colorDescriptions.getOrDefault(color, color + "车身");

        // 构建提示词 - 描述期望的结果(根据文档建议)
        return String.format(
            "一辆%s的汽车,车漆光滑有光泽",
            colorDesc
        );
    }
}

