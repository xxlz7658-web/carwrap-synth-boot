package com.cwsynth.carwrapsynthboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.dto.TexturePositionSaveDTO;
import com.cwsynth.carwrapsynthboot.service.TexturePositionService;
import com.cwsynth.carwrapsynthboot.vo.TexturePositionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 贴图位置管理控制器（管理后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/position")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "贴图位置管理", description = "贴图位置的增删改查、状态管理等接口")
public class TexturePositionController {

    private final TexturePositionService texturePositionService;

    @Operation(summary = "分页查询位置列表", description = "支持关键词搜索和状态过滤")
    @GetMapping("/list")
    public Result<IPage<TexturePositionVO>> getPositionList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam(required = false) Integer status) {

        log.info("分页查询位置列表，page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);

        IPage<TexturePositionVO> result = texturePositionService.getPositionList(page, size, keyword, status);

        return Result.success(result);
    }

    @Operation(summary = "获取所有位置", description = "不分页，返回所有位置列表")
    @GetMapping("/all")
    public Result<List<TexturePositionVO>> getAllPositions() {
        log.info("获取所有位置");

        List<TexturePositionVO> list = texturePositionService.getAllPositions();

        return Result.success(list);
    }

    @Operation(summary = "获取位置详情", description = "根据ID获取位置详情")
    @GetMapping("/{id}")
    public Result<TexturePositionVO> getPositionById(
            @Parameter(description = "位置ID") @PathVariable Long id) {
        log.info("根据ID获取位置详情，id: {}", id);

        TexturePositionVO vo = texturePositionService.getPositionById(id);

        if (vo == null) {
            return Result.error("位置不存在");
        }
        
        return Result.success(vo);
    }

    @Operation(summary = "保存位置", description = "新增或编辑位置，有ID为编辑，无ID为新增")
    @PostMapping("/save")
    public Result<String> savePosition(@Validated @RequestBody TexturePositionSaveDTO dto) {
        log.info("保存位置，dto: {}", dto);

        boolean success = texturePositionService.savePosition(dto);

        if (success) {
            return Result.success(dto.getId() == null ? "新增成功" : "编辑成功");
        } else {
            return Result.error(dto.getId() == null ? "新增失败" : "编辑失败");
        }
    }

    @Operation(summary = "删除位置", description = "根据ID删除位置（逻辑删除）")
    @DeleteMapping("/{id}")
    public Result<String> deletePosition(
            @Parameter(description = "位置ID") @PathVariable Long id) {
        log.info("删除位置，id: {}", id);

        boolean success = texturePositionService.deletePosition(id);

        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    @Operation(summary = "批量删除位置", description = "批量删除多个位置")
    @DeleteMapping("/batch")
    public Result<String> batchDelete(@RequestBody List<Long> ids) {
        log.info("批量删除位置，ids: {}", ids);

        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的位置");
        }

        boolean success = texturePositionService.batchDelete(ids);

        if (success) {
            return Result.success("批量删除成功");
        } else {
            return Result.error("批量删除失败");
        }
    }

    @Operation(summary = "更新位置状态", description = "启用或禁用位置")
    @PutMapping("/status/{id}")
    public Result<String> updateStatus(
            @Parameter(description = "位置ID") @PathVariable Long id,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam Integer status) {
        log.info("更新位置状态，id: {}, status: {}", id, status);
        
        if (status == null || (status != 0 && status != 1)) {
            return Result.error("状态参数错误");
        }
        
        boolean success = texturePositionService.updateStatus(id, status);
        
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    @Operation(summary = "设置热门状态", description = "设置位置是否为热门")
    @PutMapping("/hot/{id}")
    public Result<String> updateHot(
            @Parameter(description = "位置ID") @PathVariable Long id,
            @Parameter(description = "是否热门：0-否，1-是") @RequestParam Integer isHot) {
        log.info("设置位置热门状态，id: {}, isHot: {}", id, isHot);

        if (isHot == null || (isHot != 0 && isHot != 1)) {
            return Result.error("热门参数错误");
        }

        boolean success = texturePositionService.updateHot(id, isHot);

        if (success) {
            return Result.success("热门状态设置成功");
        } else {
            return Result.error("热门状态设置失败");
        }
    }
}

