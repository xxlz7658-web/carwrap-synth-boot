package com.cwsynth.carwrapsynthboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.dto.VideoPromptSaveDTO;
import com.cwsynth.carwrapsynthboot.service.VideoPromptService;
import com.cwsynth.carwrapsynthboot.vo.VideoPromptVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 视频提示词模板管理控制器（管理后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/video-prompt")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "视频模板管理", description = "视频提示词模板的增删改查、状态管理等接口")
public class VideoPromptController {

    private final VideoPromptService videoPromptService;

    @Operation(summary = "分页查询模板列表", description = "支持关键词搜索和状态过滤")
    @GetMapping("/list")
    public Result<Page<VideoPromptVO>> getPromptList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "关键字（模板名称或提示词）") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam(required = false) Integer status) {
        log.info("查询视频模板列表，page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);
        Page<VideoPromptVO> pageResult = videoPromptService.getPromptList(page, size, keyword, status);
        return Result.success(pageResult);
    }

    @Operation(summary = "获取所有模板", description = "不分页，返回所有启用的模板列表，用于下拉选择")
    @GetMapping("/all")
    public Result<List<VideoPromptVO>> getAllPrompts() {
        log.info("获取所有视频模板");
        List<VideoPromptVO> list = videoPromptService.getAllPrompts();
        return Result.success(list);
    }

    @Operation(summary = "获取模板详情", description = "根据ID获取模板详情")
    @GetMapping("/{id}")
    public Result<VideoPromptVO> getPromptById(
            @Parameter(description = "模板ID") @PathVariable Long id) {
        log.info("获取视频模板详情，id: {}", id);
        VideoPromptVO vo = videoPromptService.getPromptById(id);
        if (vo == null) {
            return Result.error("模板不存在");
        }
        return Result.success(vo);
    }

    @Operation(summary = "保存模板", description = "新增或编辑模板，有ID为编辑，无ID为新增")
    @PostMapping("/save")
    public Result<Void> savePrompt(@RequestBody @Valid VideoPromptSaveDTO dto) {
        log.info("保存视频模板，dto: {}", dto);
        videoPromptService.savePrompt(dto);
        return Result.success(dto.getId() == null ? "新增成功" : "编辑成功", null);
    }

    @Operation(summary = "删除模板", description = "根据ID删除模板（逻辑删除）")
    @DeleteMapping("/{id}")
    public Result<Void> deletePrompt(
            @Parameter(description = "模板ID") @PathVariable Long id) {
        log.info("删除视频模板，id: {}", id);
        videoPromptService.deletePrompt(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "批量删除模板", description = "批量删除多个模板")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        log.info("批量删除视频模板，ids: {}", ids);
        videoPromptService.batchDelete(ids);
        return Result.success("批量删除成功", null);
    }

    @Operation(summary = "更新模板状态", description = "启用或禁用模板")
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(
            @Parameter(description = "模板ID") @PathVariable Long id,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam Integer status) {
        log.info("更新视频模板状态，id: {}, status: {}", id, status);
        videoPromptService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    @Operation(summary = "设置热门状态", description = "设置模板是否为热门推荐")
    @PutMapping("/hot/{id}")
    public Result<Void> updateHot(
            @Parameter(description = "模板ID") @PathVariable Long id,
            @Parameter(description = "是否热门：0-否，1-是") @RequestParam Integer isHot) {
        log.info("设置视频模板热门状态，id: {}, isHot: {}", id, isHot);
        videoPromptService.updateHot(id, isHot);
        return Result.success("设置成功", null);
    }

    @Operation(summary = "更新排序", description = "更新模板的排序序号")
    @PutMapping("/sort/{id}")
    public Result<Void> updateSortOrder(
            @Parameter(description = "模板ID") @PathVariable Long id,
            @Parameter(description = "排序序号") @RequestParam Integer sortOrder) {
        log.info("更新视频模板排序，id: {}, sortOrder: {}", id, sortOrder);
        videoPromptService.updateSortOrder(id, sortOrder);
        return Result.success("排序更新成功", null);
    }
}

