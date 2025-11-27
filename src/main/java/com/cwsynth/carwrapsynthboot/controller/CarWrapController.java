package com.cwsynth.carwrapsynthboot.controller;

import com.cwsynth.carwrapsynthboot.service.CarRecolorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * 车辆换色控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/car")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CarWrapController {

    private final CarRecolorService carRecolorService;

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "message", "服务正常运行");
    }

    /**
     * 一键换色
     * POST /api/car/recolor?color=哑光战斗灰
     * form-data: file=car.jpg
     *
     * @param file 车辆图片文件
     * @param color 目标颜色描述
     * @return 换色后的图片URL
     */
    @PostMapping(value = "/recolor", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> recolor(
            @RequestParam("file") MultipartFile file,
            @RequestParam("color") String color) throws IOException {

        log.info("收到换色请求，颜色: {}, 文件名: {}", color, file.getOriginalFilename());

        // 创建临时文件
        File tempFile = File.createTempFile("car_", ".jpg");
        try {
            // 保存上传的文件
            file.transferTo(tempFile);

            // 调用换色服务
            String resultUrl = carRecolorService.recolor(tempFile, color);

            return Map.of("imageUrl", resultUrl);
        } finally {
            // 清理临时文件
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * 为车辆应用纹理贴图（使用豆包AI）
     * POST /api/car/recolor-with-texture
     * form-data: image=car.jpg, texture=texture.png, color=红色（可选）, position=引擎盖（可选）
     *
     * @param imageFile   车辆图片文件
     * @param textureFile 纹理/贴图文件
     * @param color       颜色描述（可选）
     * @param position    贴纸位置（可选）：全车车身、引擎盖、车门、车顶、引擎盖+车门等
     * @return 应用纹理后的图片URL
     */
    @PostMapping(value = "/recolor-with-texture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> recolorWithTexture(
            @RequestParam("image") MultipartFile imageFile,
            @RequestParam("texture") MultipartFile textureFile,
            @RequestParam(value = "color", required = false) String color,
            @RequestParam(value = "position", required = false, defaultValue = "全车车身") String position) throws IOException {

        log.info("收到纹理贴图请求（豆包AI）, 车辆: {}, 纹理: {}, 颜色: {}, 位置: {}",
                imageFile.getOriginalFilename(), textureFile.getOriginalFilename(), color, position);

        File tempImageFile = File.createTempFile("car_", ".jpg");
        File tempTextureFile = File.createTempFile("texture_", ".png");

        try {
            imageFile.transferTo(tempImageFile);
            textureFile.transferTo(tempTextureFile);

            String resultUrl = carRecolorService.recolorWithTexture(tempImageFile, tempTextureFile, color, position);

            return Map.of("imageUrl", resultUrl);
        } finally {
            if (tempImageFile.exists()) {
                tempImageFile.delete();
            }
            if (tempTextureFile.exists()) {
                tempTextureFile.delete();
            }
        }
    }
}


