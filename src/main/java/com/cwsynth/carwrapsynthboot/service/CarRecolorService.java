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

    private final AliyunHDSegmentService aliyunHDSegmentService;
    private final ViapiFileService viapiFileService;
    private final ColorReplacementService colorReplacementService;
    private final MinioService minioService;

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
        String maskBase64 = aliyunHDSegmentService.segmentVehicle(ossImageUrl);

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
     * 为车辆应用纹理贴图
     *
     * @param imageFile   车辆图片文件
     * @param textureFile 纹理/贴图文件
     * @return 应用纹理后的图片URL
     */
    @SneakyThrows
    public String recolorWithTexture(File imageFile, File textureFile, String colorPrompt, String customMaskBase64) {
        log.info("开始应用车辆纹理，原图: {}, 纹理: {}, 颜色: {}", imageFile.getName(), textureFile.getName(), colorPrompt);

        String maskBase64;
        // 检查是否提供了自定义蒙版
        if (customMaskBase64 != null && !customMaskBase64.isEmpty()) {
            log.info("使用用户提供的自定义蒙版");
            maskBase64 = customMaskBase64;
        } else {
            // 1. 上传图片到阿里云官方OSS获取URL
            log.info("上传原始车辆图片到OSS...");
            String ossImageUrl = viapiFileService.upload(imageFile.getAbsolutePath());

            // 2. 调用阿里云视觉智能进行通用分割，获取mask
            log.info("调用阿里云通用分割获取车身蒙版...");
            maskBase64 = aliyunHDSegmentService.segmentVehicle(ossImageUrl);
        }

        // 3. 读取原始图像和纹理图像
        log.info("读取原始图像和纹理图像...");
        try {
            javax.imageio.ImageIO.setUseCache(false);
            java.awt.image.BufferedImage originalImage = javax.imageio.ImageIO.read(imageFile);
            java.awt.image.BufferedImage textureImage = javax.imageio.ImageIO.read(textureFile);

            // 4. 应用纹理到车身
            log.info("开始执行纹理映射...");
            java.awt.image.BufferedImage resultImage = colorReplacementService.replaceColorWithTexture(originalImage, maskBase64, textureImage, colorPrompt);

            // 5. 保存结果到临时文件
            log.info("保存结果图像到临时文件...");
            File resultFile = colorReplacementService.saveToTempFile(resultImage);

            // 6. 上传到MinIO
            log.info("上传结果到MinIO...");
            String objectName = "texture/" + System.currentTimeMillis() + ".png";
            String resultUrl = minioService.uploadFile(resultFile, objectName);

            // 7. 清理临时文件
            resultFile.delete();

            log.info("车辆纹理应用完成，结果URL: {}", resultUrl);
            return resultUrl;
        } catch (java.io.IOException e) {
            log.error("处理图像时出错", e);
            throw new RuntimeException("处理图像时出错", e);
        }
    }



    /**
     * 从字节数组进行换色
     */

    /**
     * 生成并返回车辆的蒙版
     *
     * @param imageFile 车辆图片文件
     * @return 蒙版的Base64编码
     */
    @SneakyThrows
    public String generateMask(File imageFile) {
        log.info("开始生成车辆蒙版，文件: {}", imageFile.getName());

        // 1. 上传图片到阿里云官方OSS获取URL
        log.info("上传图片到阿里云官方OSS...");
        String ossImageUrl = viapiFileService.upload(imageFile.getAbsolutePath());

        // 2. 调用阿里云视觉智能进行通用分割，获取mask
        log.info("调用阿里云通用分割...");
        String maskBase64 = aliyunHDSegmentService.segmentVehicle(ossImageUrl);

        log.info("车辆蒙版生成完成");
        return maskBase64;
    }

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

