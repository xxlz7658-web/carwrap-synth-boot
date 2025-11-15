package com.cwsynth.carwrapsynthboot.service;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;

/**
 * 车辆换色服务
 * 使用阿里云通用分割 + HSV颜色替换实现精确换色
 * 保持车型不变，只改变颜色
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CarRecolorService {

    private final AliyunVisionService aliyunVisionService;
    private final ViapiFileService viapiFileService;
    private final ColorReplacementService colorReplacementService;
    private final MinioService minioService;
    private final QwenVLService qwenVLService;
    private final CarWrapColorService carWrapColorService;


    /**
     * 车辆换色（智能模式）
     * 使用通义千问VL识别原车颜色，从数据库获取HSV参数
     *
     * @param imageFile 车辆图片文件
     * @param targetColorName 目标颜色名称（如：红色、蓝色）
     * @return 换色后的图片URL
     */
    @SneakyThrows
    public String recolorSmart(File imageFile, String targetColorName) {
        log.info("开始智能车辆换色，目标颜色: {}, 文件: {}", targetColorName, imageFile.getName());

        // 1. 使用通义千问VL识别原车颜色
        log.info("识别原车颜色...");
        String originalColor = qwenVLService.detectVehicleColor(imageFile);
        log.info("原车颜色: {}", originalColor);

        // 2. 上传图片到阿里云官方OSS获取URL
        log.info("上传图片到阿里云官方OSS...");
        String ossImageUrl = viapiFileService.upload(imageFile.getAbsolutePath());

        // 3. 调用阿里云视觉智能进行通用分割，获取mask
        log.info("调用阿里云通用分割...");
        String maskBase64 = aliyunVisionService.segmentVehicle(ossImageUrl);

        // 4. 读取原始图像
        log.info("读取原始图像...");
        javax.imageio.ImageIO.setUseCache(false);
        java.awt.image.BufferedImage originalImage = javax.imageio.ImageIO.read(imageFile);

        // 5. 从数据库获取目标颜色的HSV参数
        log.info("获取目标颜色HSV参数...");
        com.cwsynth.carwrapsynthboot.entity.CarWrapColor targetColor =
            carWrapColorService.getColorByName(targetColorName);

        if (targetColor == null) {
            throw new RuntimeException("未找到目标颜色配置: " + targetColorName);
        }

        // 6. 应用HSV颜色替换
        log.info("应用HSV颜色替换: H={}, S={}, V={}",
            targetColor.getHueShift(), targetColor.getSaturationMul(), targetColor.getValueMul());

        java.awt.image.BufferedImage resultImage = colorReplacementService.replaceColorWithCustomParams(
            originalImage,
            maskBase64,
            targetColor.getHueShift(),
            targetColor.getSaturationMul(),
            targetColor.getValueMul()
        );

        // 7. 保存结果到临时文件
        log.info("保存结果图像到临时文件...");
        File resultFile = colorReplacementService.saveToTempFile(resultImage);

        // 8. 上传到MinIO
        log.info("上传结果到MinIO...");
        String objectName = "recolor/" + System.currentTimeMillis() + ".png";
        String resultUrl = minioService.uploadFile(resultFile, objectName);

        // 9. 清理临时文件
        resultFile.delete();

        log.info("智能车辆换色完成，原色: {}, 目标色: {}, 结果URL: {}",
            originalColor, targetColorName, resultUrl);
        return resultUrl;
    }

    /**
     * 车辆换色
     *
     * @param imageFile 车辆图片文件
     * @param colorPrompt 颜色描述（如：红色、蓝色、白色、黑色、银色、金色）
     * @return 换色后的图片URL
     */
    @SneakyThrows
    public String recolor(File imageFile, String colorPrompt) {
        log.info("开始车辆换色，颜色: {}, 文件: {}", colorPrompt, imageFile.getName());

        // 1. 上传图片到阿里云官方OSS获取URL
        log.info("上传图片到阿里云官方OSS...");
        String ossImageUrl = viapiFileService.upload(imageFile.getAbsolutePath());

        // 2. 调用阿里云视觉智能进行通用分割，获取mask
        log.info("调用阿里云通用分割...");
        String maskBase64 = aliyunVisionService.segmentVehicle(ossImageUrl);

        // 3. 读取原始图像
        log.info("读取原始图像...");
        javax.imageio.ImageIO.setUseCache(false);
        java.awt.image.BufferedImage originalImage = javax.imageio.ImageIO.read(imageFile);

        // 4. 使用HSV颜色替换（保持车型不变）
        log.info("执行HSV颜色替换...");
        java.awt.image.BufferedImage resultImage = colorReplacementService.replaceColor(
            originalImage,
            maskBase64,
            colorPrompt
        );

        // 5. 保存结果到临时文件
        log.info("保存结果图像到临时文件...");
        File resultFile = colorReplacementService.saveToTempFile(resultImage);

        // 6. 上传到MinIO
        log.info("上传结果到MinIO...");
        String objectName = "recolor/" + System.currentTimeMillis() + ".png";
        String resultUrl = minioService.uploadFile(resultFile, objectName);

        // 7. 清理临时文件
        resultFile.delete();

        log.info("车辆换色完成，结果URL: {}", resultUrl);
        return resultUrl;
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

