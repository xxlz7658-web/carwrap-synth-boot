package com.cwsynth.carwrapsynthboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.service.VideoGenerationService;
import com.cwsynth.carwrapsynthboot.vo.VideoGenerationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 视频生成记录管理控制器（管理后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/video-generation")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "视频生成记录管理", description = "视频生成记录的查询、删除、统计等接口")
public class VideoGenerationController {

    private final VideoGenerationService videoGenerationService;

    @Operation(summary = "分页查询生成记录", description = "支持用户ID、模板ID、状态过滤")
    @GetMapping("/list")
    public Result<Page<VideoGenerationVO>> getGenerationList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "模板ID") @RequestParam(required = false) Long promptId,
            @Parameter(description = "生成状态：0-处理中，1-成功，2-失败") @RequestParam(required = false) Integer status) {
        log.info("查询视频生成记录列表，page: {}, size: {}, userId: {}, promptId: {}, status: {}",
                page, size, userId, promptId, status);
        Page<VideoGenerationVO> pageResult = videoGenerationService.getGenerationList(page, size, userId, promptId, status);
        return Result.success(pageResult);
    }

    @Operation(summary = "获取记录详情", description = "根据ID获取视频生成记录详情")
    @GetMapping("/{id}")
    public Result<VideoGenerationVO> getGenerationById(
            @Parameter(description = "记录ID") @PathVariable Long id) {
        log.info("获取视频生成记录详情，id: {}", id);
        VideoGenerationVO vo = videoGenerationService.getGenerationById(id);
        if (vo == null) {
            return Result.error("记录不存在");
        }
        return Result.success(vo);
    }

    @Operation(summary = "删除记录", description = "根据ID删除视频生成记录（逻辑删除）")
    @DeleteMapping("/{id}")
    public Result<Void> deleteGeneration(
            @Parameter(description = "记录ID") @PathVariable Long id) {
        log.info("删除视频生成记录，id: {}", id);
        videoGenerationService.deleteGeneration(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "批量删除记录", description = "批量删除多个视频生成记录")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        log.info("批量删除视频生成记录，ids: {}", ids);
        videoGenerationService.batchDelete(ids);
        return Result.success("批量删除成功", null);
    }

    @Operation(summary = "获取统计数据", description = "获取视频生成的统计数据，包括总数、成功数、失败数、成功率等")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        log.info("获取视频生成统计数据");
        Map<String, Object> stats = videoGenerationService.getStatistics();
        return Result.success(stats);
    }
}

