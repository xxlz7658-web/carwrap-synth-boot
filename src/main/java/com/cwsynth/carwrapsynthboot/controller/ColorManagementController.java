package com.cwsynth.carwrapsynthboot.controller;

import com.cwsynth.carwrapsynthboot.entity.CarWrapColor;
import com.cwsynth.carwrapsynthboot.service.CarWrapColorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 配色管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/color")
@RequiredArgsConstructor
public class ColorManagementController {

    private final CarWrapColorService colorService;

    /**
     * 获取所有启用的配色列表
     * GET /api/color/list
     */
    @GetMapping("/list")
    public Map<String, Object> listColors() {
        List<CarWrapColor> colors = colorService.getAllEnabledColors();
        return Map.of("colors", colors);
    }

    /**
     * 添加新配色
     * POST /api/color/add
     * {
     *   "colorName": "樱花粉",
     *   "colorCode": "#FFB6C1",
     *   "hueShift": 0.92,
     *   "saturationMul": 0.8,
     *   "valueMul": 1.2
     * }
     */
    @PostMapping("/add")
    public Map<String, String> addColor(@RequestBody CarWrapColor color) {
        colorService.addColor(color);
        return Map.of("message", "配色添加成功");
    }

    /**
     * 更新配色
     * PUT /api/color/update
     */
    @PutMapping("/update")
    public Map<String, String> updateColor(@RequestBody CarWrapColor color) {
        colorService.updateColor(color);
        return Map.of("message", "配色更新成功");
    }

    /**
     * 删除配色
     * DELETE /api/color/delete/{id}
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, String> deleteColor(@PathVariable Long id) {
        colorService.deleteColor(id);
        return Map.of("message", "配色删除成功");
    }
}

