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
     * 智能换色（推荐）
     * POST /api/car/recolor-smart?color=红色
     * form-data: file=car.jpg
     *
     * 使用通义千问VL识别原车颜色，从数据库获取HSV参数进行换色
     *
     * @param file 车辆图片文件
     * @param color 目标颜色名称
     * @return 换色后的图片URL
     */
    @PostMapping(value = "/recolor-smart", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> recolorSmart(
            @RequestParam("file") MultipartFile file,
            @RequestParam("color") String color) throws IOException {

        log.info("收到智能换色请求，颜色: {}, 文件名: {}", color, file.getOriginalFilename());

        // 创建临时文件
        File tempFile = File.createTempFile("car_", ".jpg");
        try {
            // 保存上传的文件
            file.transferTo(tempFile);

            // 调用智能换色服务
            String resultUrl = carRecolorService.recolorSmart(tempFile, color);

            return Map.of("imageUrl", resultUrl);
        } finally {
            // 清理临时文件
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * 一键换色（传统模式）
     * POST /api/car/recolor?color=红色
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
}

