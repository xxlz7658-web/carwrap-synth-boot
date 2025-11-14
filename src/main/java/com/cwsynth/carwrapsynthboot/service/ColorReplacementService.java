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
     * 替换图像颜色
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

    /**
     * 将纹理应用到图像的指定区域
     *
     * @param originalImage 原始图像
     * @param maskBase64    Base64编码的蒙版，指定应用纹理的区域
     * @param textureImage  纹理图像
     * @return 应用纹理后的图像
     */
    public BufferedImage applyTexture(BufferedImage originalImage, String maskBase64, BufferedImage textureImage) throws IOException {
        log.info("开始应用纹理...");

        // 解码mask图像
        byte[] maskBytes = Base64.getDecoder().decode(maskBase64);
        BufferedImage maskImage = ImageIO.read(new ByteArrayInputStream(maskBytes));

        // 创建结果图像
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        BufferedImage resultImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        int textureWidth = textureImage.getWidth();
        int textureHeight = textureImage.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // 如果像素在蒙版的白色区域内，则应用纹理
                if (isMaskWhite(maskImage, x, y)) {
                    // 获取原始像素的RGB和HSV值
                    int originalRgb = originalImage.getRGB(x, y);
                    Color originalColor = new Color(originalRgb);
                    float[] originalHsv = Color.RGBtoHSB(originalColor.getRed(), originalColor.getGreen(), originalColor.getBlue(), null);

                    // 获取纹理像素（平铺模式）
                    int textureX = x % textureWidth;
                    int textureY = y % textureHeight;
                    int textureRgb = textureImage.getRGB(textureX, textureY);
                    Color textureColor = new Color(textureRgb, true); // 使用true来处理透明度

                    // 如果纹理像素是透明的，则跳过，保持原图
                    if (textureColor.getAlpha() == 0) {
                        resultImage.setRGB(x, y, originalRgb);
                        continue;
                    }

                    float[] textureHsv = Color.RGBtoHSB(textureColor.getRed(), textureColor.getGreen(), textureColor.getBlue(), null);

                    // 融合：使用Overlay混合模式将纹理和原图融合
                    int finalRgb = applyOverlayBlend(originalRgb, textureRgb);
                    resultImage.setRGB(x, y, finalRgb);
                } else {
                    // 不在蒙版区域的像素保持原样
                    resultImage.setRGB(x, y, originalImage.getRGB(x, y));
                }
            }
        }

        log.info("纹理应用完成");
        return resultImage;
    }

    /**
     * 将纹理应用到图像的指定区域，并进行颜色调整
     *
     * @param originalImage 原始图像
     * @param maskBase64    Base64编码的蒙版
     * @param textureImage  纹理图像
     * @param colorPrompt   目标颜色
     * @return 应用纹理和颜色后的图像
     */
    public BufferedImage replaceColorWithTexture(BufferedImage originalImage, String maskBase64, BufferedImage textureImage, String colorPrompt) throws IOException {
        log.info("开始应用纹理并调整颜色，颜色: {}", colorPrompt);

        // 步骤1: 先将纹理应用到车身上
        BufferedImage texturedImage = applyTexture(originalImage, maskBase64, textureImage);

        // 如果未提供颜色，直接返回仅贴纹理的结果
        if (colorPrompt == null || colorPrompt.isBlank()) {
            log.info("未提供颜色，跳过颜色调整，仅应用纹理");
            return texturedImage;
        }

        // 步骤2: 对已经贴上纹理的图片进行颜色调整
        BufferedImage finalImage = replaceColor(texturedImage, maskBase64, colorPrompt);

        log.info("纹理和颜色应用完成");
        return finalImage;
    }


    /**
     * 应用叠加混合模式
     * @param baseRgb 底层颜色
     * @param overlayRgb 顶层颜色（纹理）
     * @return 混合后的颜色
     */
    private int applyOverlayBlend(int baseRgb, int overlayRgb) {
        int r1 = (baseRgb >> 16) & 0xFF;
        int g1 = (baseRgb >> 8) & 0xFF;
        int b1 = baseRgb & 0xFF;

        int r2 = (overlayRgb >> 16) & 0xFF;
        int g2 = (overlayRgb >> 8) & 0xFF;
        int b2 = overlayRgb & 0xFF;

        int finalR = blendChannel(r1, r2);
        int finalG = blendChannel(g1, g2);
        int finalB = blendChannel(b1, b2);

        return (finalR << 16) | (finalG << 8) | finalB;
    }

    private int blendChannel(int base, int overlay) {
        float baseF = base / 255.0f;
        float overlayF = overlay / 255.0f;
        float resultF;

        if (baseF < 0.5) {
            resultF = 2 * baseF * overlayF;
        } else {
            resultF = 1 - 2 * (1 - baseF) * (1 - overlayF);
        }

        return (int) (Math.min(1.0f, resultF) * 255);
    }

}


