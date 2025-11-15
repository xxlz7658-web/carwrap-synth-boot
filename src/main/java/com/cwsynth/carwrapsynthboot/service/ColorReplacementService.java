package com.cwsynth.carwrapsynthboot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;

/**
 * 颜色替换服务
 * 使用HSV颜色空间进行颜色替换，保持车型不变
 */
@Slf4j
@Service
public class ColorReplacementService {

    /**
     * 颜色参数类
     */
    private static class ColorParams {
        float hueShift;      // 色相偏移（0.0-1.0）
        float saturationMul; // 饱和度倍数
        float valueMul;      // 明度倍数

        ColorParams(float hueShift, float saturationMul, float valueMul) {
            this.hueShift = hueShift;
            this.saturationMul = saturationMul;
            this.valueMul = valueMul;
        }
    }

    /**
     * 颜色映射表
     * HSV颜色空间：
     * - H (Hue): 色相，0.0-1.0 对应 0°-360°
     * - S (Saturation): 饱和度，0.0-1.0
     * - V (Value): 明度，0.0-1.0
     */
    private static final Map<String, ColorParams> COLOR_MAP = Map.of(
        "红色", new ColorParams(0.0f, 1.0f, 1.0f),      // 红色：H=0°
        "蓝色", new ColorParams(0.67f, 1.0f, 1.0f),    // 蓝色：H=240°
        "白色", new ColorParams(0.0f, 0.0f, 1.5f),     // 白色：零饱和度，高明度
        "黑色", new ColorParams(0.0f, 0.0f, 0.3f),     // 黑色：零饱和度，低明度
        "银色", new ColorParams(0.0f, 0.0f, 0.8f),     // 银色：零饱和度，中等明度
        "金色", new ColorParams(0.12f, 0.7f, 1.0f)     // 金色：H=43°
    );

    /**
     * 替换图像颜色（使用预定义颜色映射）
     *
     * @param originalImage 原始图像
     * @param maskBase64 mask图像的Base64编码（白色=需要换色的区域）
     * @param targetColor 目标颜色
     * @return 换色后的图像
     */
    public BufferedImage replaceColor(BufferedImage originalImage, String maskBase64, String targetColor) throws IOException {
        log.info("开始颜色替换：目标颜色={}", targetColor);

        // 1. 解码mask图像
        byte[] maskBytes = Base64.getDecoder().decode(maskBase64);
        BufferedImage maskImage = ImageIO.read(new ByteArrayInputStream(maskBytes));

        // 2. 获取颜色参数
        ColorParams colorParams = COLOR_MAP.getOrDefault(targetColor, new ColorParams(0.0f, 1.0f, 1.0f));
        log.info("颜色参数：hueShift={}, satMul={}, valMul={}",
            colorParams.hueShift, colorParams.saturationMul, colorParams.valueMul);

        return replaceColorWithParams(originalImage, maskImage, colorParams);
    }

    /**
     * 替换图像颜色（使用自定义HSV参数）
     *
     * @param originalImage 原始图像
     * @param maskBase64 mask图像的Base64编码（白色=需要换色的区域）
     * @param hueShift HSV色相偏移（0.0-1.0）
     * @param saturationMul HSV饱和度倍数
     * @param valueMul HSV明度倍数
     * @return 换色后的图像
     */
    public BufferedImage replaceColorWithCustomParams(
            BufferedImage originalImage,
            String maskBase64,
            float hueShift,
            float saturationMul,
            float valueMul) throws IOException {

        log.info("开始颜色替换（自定义参数）：H={}, S={}, V={}", hueShift, saturationMul, valueMul);

        // 1. 解码mask图像
        byte[] maskBytes = Base64.getDecoder().decode(maskBase64);
        BufferedImage maskImage = ImageIO.read(new ByteArrayInputStream(maskBytes));

        // 2. 创建颜色参数
        ColorParams colorParams = new ColorParams(hueShift, saturationMul, valueMul);

        return replaceColorWithParams(originalImage, maskImage, colorParams);
    }

    /**
     * 核心颜色替换方法
     */
    private BufferedImage replaceColorWithParams(
            BufferedImage originalImage,
            BufferedImage maskImage,
            ColorParams colorParams) {

        // 3. 创建结果图像
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        BufferedImage resultImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // 4. 逐像素处理
        int processedPixels = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // 检查mask：白色区域需要换色
                if (isMaskWhite(maskImage, x, y)) {
                    // 获取原始像素
                    int rgb = originalImage.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;

                    // 转换到HSV
                    float[] hsv = Color.RGBtoHSB(r, g, b, null);

                    // 修改HSV值
                    float newH = colorParams.hueShift;

                    // 对于黑白灰色系（saturationMul=0），直接设置饱和度为0
                    // 对于有色系，保持原图饱和度并乘以倍数
                    float newS;
                    if (colorParams.saturationMul == 0.0f) {
                        newS = 0.0f;  // 黑白灰：零饱和度
                    } else {
                        newS = Math.min(1.0f, hsv[1] * colorParams.saturationMul);
                    }

                    // 明度：保持原图明度并乘以倍数
                    float newV = Math.min(1.0f, hsv[2] * colorParams.valueMul);

                    // 转换回RGB
                    int newRgb = Color.HSBtoRGB(newH, newS, newV);
                    resultImage.setRGB(x, y, newRgb);
                    processedPixels++;
                } else {
                    // 保持原样
                    resultImage.setRGB(x, y, originalImage.getRGB(x, y));
                }
            }
        }

        log.info("颜色替换完成，处理了{}个像素", processedPixels);
        return resultImage;
    }

    /**
     * 检查mask像素是否为白色
     */
    private boolean isMaskWhite(BufferedImage mask, int x, int y) {
        int rgb = mask.getRGB(x, y);
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        
        // 白色或接近白色
        return (r > 200 && g > 200 && b > 200);
    }

    /**
     * 将BufferedImage转换为Base64
     */
    public String imageToBase64(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        return Base64.getEncoder().encodeToString(baos.toByteArray());
    }

    /**
     * 保存图像到临时文件
     */
    public File saveToTempFile(BufferedImage image) throws IOException {
        File tempFile = File.createTempFile("recolor_", ".png");
        ImageIO.write(image, "PNG", tempFile);
        log.info("图像已保存到临时文件: {}", tempFile.getAbsolutePath());
        return tempFile;
    }
}

