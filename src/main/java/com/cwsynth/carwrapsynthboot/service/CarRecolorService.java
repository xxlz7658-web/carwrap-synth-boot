package com.cwsynth.carwrapsynthboot.service;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;

/**
 * 车辆换色服务
 * 使用豆包AI进行车辆换色（不再依赖阿里云）
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CarRecolorService {

    private final DoubaoImageService doubaoImageService;

    /**
     * 车辆换色 - 使用豆包AI
     *
     * @param imageFile 车辆图片文件
     * @param colorPrompt 颜色描述（如：红色、蓝色、白色、黑色、银色、金色、哑光战斗灰等）
     * @return 换色后的图片URL
     */
    @SneakyThrows
    public String recolor(File imageFile, String colorPrompt) {
        log.info("开始车辆换色（豆包AI），颜色: {}, 文件: {}", colorPrompt, imageFile.getName());
        return doubaoImageService.generateRecoloredImage(imageFile, colorPrompt);
    }

    /**
     * 为车辆应用纹理贴图 - 使用豆包AI
     *
     * @param imageFile   车辆图片文件
     * @param textureFile 纹理/贴图文件
     * @param colorPrompt 颜色描述（可选）
     * @param position    贴纸位置（可选）
     * @return 应用纹理后的图片URL
     */
    @SneakyThrows
    public String recolorWithTexture(File imageFile, File textureFile, String colorPrompt, String position) {
        log.info("开始应用车辆纹理（豆包AI），原图: {}, 纹理: {}, 颜色: {}, 位置: {}",
                imageFile.getName(), textureFile.getName(), colorPrompt, position);
        return doubaoImageService.generateTexturedImage(imageFile, textureFile, colorPrompt, position);
    }

    /**
     * 从字节数组进行换色
     */
    @SneakyThrows
    public String recolorFromBytes(byte[] imageBytes, String colorPrompt) {
        File tempFile = File.createTempFile("car_", ".jpg");
        try {
            Files.write(tempFile.toPath(), imageBytes);
            return recolor(tempFile, colorPrompt);
        } finally {
            tempFile.delete();
        }
    }
}

