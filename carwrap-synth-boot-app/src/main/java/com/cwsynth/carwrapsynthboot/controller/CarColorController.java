package com.cwsynth.carwrapsynthboot.controller;

import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.service.CarColorService;
import com.cwsynth.carwrapsynthboot.vo.CarColorVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 颜色控制器（小程序端）
 */
@Slf4j
@RestController
@RequestMapping("/api/color")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CarColorController {

    private final CarColorService carColorService;

    /**
     * 获取颜色列表
     *
     * @param isHot 是否只查询热门，null-全部，1-热门
     * @return 颜色列表
     */
    @GetMapping("/list")
    public Result<List<CarColorVO>> getColorList(@RequestParam(required = false) Integer isHot) {
        log.info("获取颜色列表，isHot: {}", isHot);
        List<CarColorVO> list = carColorService.getColorList(isHot);
        return Result.success(list);
    }

    /**
     * 获取热门颜色
     *
     * @return 热门颜色列表
     */
    @GetMapping("/hot")
    public Result<List<CarColorVO>> getHotColors() {
        log.info("获取热门颜色");
        List<CarColorVO> list = carColorService.getColorList(1);
        return Result.success(list);
    }

    /**
     * 根据ID获取颜色详情
     *
     * @param id 颜色ID
     * @return 颜色详情
     */
    @GetMapping("/{id}")
    public Result<CarColorVO> getColorById(@PathVariable Long id) {
        log.info("获取颜色详情，id: {}", id);
        com.cwsynth.carwrapsynthboot.entity.CarColor color = carColorService.getColorById(id);
        if (color == null) {
            return Result.error("颜色不存在");
        }

        CarColorVO vo = new CarColorVO();
        org.springframework.beans.BeanUtils.copyProperties(color, vo);
        return Result.success(vo);
    }
}

