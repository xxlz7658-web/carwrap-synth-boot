package com.cwsynth.carwrapsynthboot.controller;

import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.entity.CarColor;
import com.cwsynth.carwrapsynthboot.entity.TexturePosition;
import com.cwsynth.carwrapsynthboot.service.CarColorService;
import com.cwsynth.carwrapsynthboot.service.CarRecolorService;
import com.cwsynth.carwrapsynthboot.service.TexturePositionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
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
    private final CarColorService carColorService;
    private final TexturePositionService texturePositionService;

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "message", "服务正常运行");
    }

    /**
     * 一键换色（使用颜色ID - 推荐）
     * POST /api/car/recolor-by-id
     * form-data: file=car.jpg, colorId=1
     *
     * @param file    车辆图片文件
     * @param colorId 颜色ID
     * @return 换色后的图片URL
     */
    @PostMapping(value = "/recolor-by-id", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, String>> recolorById(
            @RequestParam("file") MultipartFile file,
            @RequestParam("colorId") Long colorId) throws IOException {

        log.info("收到换色请求（颜色ID），colorId: {}, 文件名: {}", colorId, file.getOriginalFilename());

        // 根据颜色ID获取颜色信息
        CarColor color = carColorService.getColorById(colorId);
        if (color == null) {
            return Result.error("颜色不存在");
        }

        log.info("使用颜色：{}，描述：{}", color.getColorName(), color.getColorDescription());

        // 创建临时文件
        File tempFile = File.createTempFile("car_", ".jpg");
        try {
            // 保存上传的文件
            file.transferTo(tempFile);

            // 使用数据库中的详细描述调用换色服务
            String resultUrl = carRecolorService.recolor(tempFile, color.getColorDescription());

            return Result.success(Map.of(
                    "imageUrl", resultUrl,
                    "colorName", color.getColorName(),
                    "colorCode", color.getColorCode() != null ? color.getColorCode() : ""
            ));
        } finally {
            // 清理临时文件
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * 一键换色（兼容旧版本 - 直接传颜色描述）
     * POST /api/car/recolor?color=哑光战斗灰
     * form-data: file=car.jpg
     *
     * @param file  车辆图片文件
     * @param color 目标颜色描述
     * @return 换色后的图片URL
     */
    @PostMapping(value = "/recolor", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> recolor(
            @RequestParam("file") MultipartFile file,
            @RequestParam("color") String color) throws IOException {

        log.info("收到换色请求（颜色描述），颜色: {}, 文件名: {}", color, file.getOriginalFilename());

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

    /**
     * 为车辆应用纹理贴图（使用ID - 推荐）
     * POST /api/car/recolor-with-texture-by-id
     * form-data: image=car.jpg, texture=texture.png, colorId=1（可选）, positionId=1
     *
     * @param imageFile   车辆图片文件
     * @param textureFile 纹理/贴图文件
     * @param colorId     颜色ID（可选）
     * @param positionId  贴图位置ID
     * @return 应用纹理后的图片URL
     */
    @PostMapping(value = "/recolor-with-texture-by-id", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, String>> recolorWithTextureById(
            @RequestParam("image") MultipartFile imageFile,
            @RequestParam("texture") MultipartFile textureFile,
            @RequestParam(value = "colorId", required = false) Long colorId,
            @RequestParam("positionId") Long positionId) throws IOException {

        log.info("收到贴图请求（使用ID），colorId: {}, positionId: {}", colorId, positionId);

        // 获取位置信息
        TexturePosition position = texturePositionService.getPositionById(positionId);
        if (position == null) {
            return Result.error("位置不存在");
        }

        // 获取颜色信息（可选）
        String colorDesc = null;
        String colorName = null;
        if (colorId != null) {
            CarColor color = carColorService.getColorById(colorId);
            if (color != null) {
                colorDesc = color.getColorDescription();
                colorName = color.getColorName();
            }
        }

        File tempImageFile = File.createTempFile("car_", ".jpg");
        File tempTextureFile = File.createTempFile("texture_", ".png");

        try {
            imageFile.transferTo(tempImageFile);
            textureFile.transferTo(tempTextureFile);

            // 使用数据库中的详细描述调用贴图服务
            String resultUrl = carRecolorService.recolorWithTexture(
                    tempImageFile,
                    tempTextureFile,
                    colorDesc,
                    position.getPositionDescription()
            );

            Map<String, String> result = new HashMap<>();
            result.put("imageUrl", resultUrl);
            result.put("positionName", position.getPositionName());
            if (colorName != null) {
                result.put("colorName", colorName);
            }

            return Result.success(result);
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

