package com.cwsynth.carwrapsynthboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.dto.CarColorSaveDTO;
import com.cwsynth.carwrapsynthboot.service.CarColorService;
import com.cwsynth.carwrapsynthboot.vo.CarColorVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 颜色管理控制器（管理后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/color")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "车衣颜色管理", description = "车衣颜色的增删改查、状态管理等接口")
public class CarColorController {

    private final CarColorService carColorService;

    @Operation(summary = "分页查询颜色列表", description = "支持关键词搜索和状态过滤")
    @GetMapping("/list")
    public Result<Page<CarColorVO>> getColorList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam(required = false) Integer status) {
        log.info("查询颜色列表，page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);
        Page<CarColorVO> pageResult = carColorService.getColorList(page, size, keyword, status);
        return Result.success(pageResult);
    }

    @Operation(summary = "获取所有颜色", description = "不分页，返回所有颜色列表")
    @GetMapping("/all")
    public Result<List<CarColorVO>> getAllColors() {
        log.info("获取所有颜色");
        List<CarColorVO> list = carColorService.getAllColors();
        return Result.success(list);
    }

    @Operation(summary = "获取颜色详情", description = "根据ID获取颜色详情")
    @GetMapping("/{id}")
    public Result<CarColorVO> getColorById(
            @Parameter(description = "颜色ID") @PathVariable Long id) {
        log.info("获取颜色详情，id: {}", id);
        CarColorVO vo = carColorService.getColorById(id);
        if (vo == null) {
            return Result.error("颜色不存在");
        }
        return Result.success(vo);
    }

    @Operation(summary = "保存颜色", description = "新增或编辑颜色，有ID为编辑，无ID为新增")
    @PostMapping("/save")
    public Result<Void> saveColor(@RequestBody @Valid CarColorSaveDTO dto) {
        log.info("保存颜色，dto: {}", dto);
        carColorService.saveColor(dto);
        return Result.success(dto.getId() == null ? "新增成功" : "编辑成功", null);
    }

    @Operation(summary = "删除颜色", description = "根据ID删除颜色（逻辑删除）")
    @DeleteMapping("/{id}")
    public Result<Void> deleteColor(
            @Parameter(description = "颜色ID") @PathVariable Long id) {
        log.info("删除颜色，id: {}", id);
        carColorService.deleteColor(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "批量删除颜色", description = "批量删除多个颜色")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        log.info("批量删除颜色，ids: {}", ids);
        carColorService.batchDelete(ids);
        return Result.success("批量删除成功", null);
    }

    @Operation(summary = "更新颜色状态", description = "启用或禁用颜色")
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(
            @Parameter(description = "颜色ID") @PathVariable Long id,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam Integer status) {
        log.info("更新颜色状态，id: {}, status: {}", id, status);
        carColorService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    @Operation(summary = "设置热门状态", description = "设置颜色是否为热门")
    @PutMapping("/hot/{id}")
    public Result<Void> updateHot(
            @Parameter(description = "颜色ID") @PathVariable Long id,
            @Parameter(description = "是否热门：0-否，1-是") @RequestParam Integer isHot) {
        log.info("设置热门，id: {}, isHot: {}", id, isHot);
        carColorService.updateHot(id, isHot);
        return Result.success("设置成功", null);
    }
}

