package com.cwsynth.carwrapsynthboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.dto.VideoGenerateRequestDTO;
import com.cwsynth.carwrapsynthboot.service.VideoGenerationService;
import com.cwsynth.carwrapsynthboot.service.VideoPromptService;
import com.cwsynth.carwrapsynthboot.vo.VideoGenerationVO;
import com.cwsynth.carwrapsynthboot.vo.VideoPromptVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 视频生成控制器（App端）
 */
@Slf4j
@RestController
@RequestMapping("/api/video")
@RequiredArgsConstructor
@Tag(name = "视频生成接口", description = "提供视频生成、查询、历史记录等功能")
public class VideoController {

    private final VideoPromptService videoPromptService;
    private final VideoGenerationService videoGenerationService;

    // ==================== 模板相关接口 ====================

    /**
     * 获取视频提示词模板列表
     */
    @GetMapping("/prompts")
    @Operation(summary = "获取视频提示词模板列表", description = "获取所有可用的视频生成模板")
    public Result<List<VideoPromptVO>> getPromptList(
            @Parameter(description = "是否热门：1-是，0-否，不传查全部")
            @RequestParam(required = false) Integer isHot) {
        List<VideoPromptVO> list = videoPromptService.getPromptList(isHot);
        return Result.success(list);
    }

    /**
     * 获取热门视频模板
     */
    @GetMapping("/prompts/hot")
    @Operation(summary = "获取热门视频模板", description = "获取推荐的热门视频模板")
    public Result<List<VideoPromptVO>> getHotPrompts() {
        List<VideoPromptVO> list = videoPromptService.getHotPrompts();
        return Result.success(list);
    }

    /**
     * 获取模板详情
     */
    @GetMapping("/prompts/{id}")
    @Operation(summary = "获取模板详情", description = "根据ID获取模板详细信息")
    public Result<VideoPromptVO> getPromptDetail(
            @Parameter(description = "模板ID", required = true)
            @PathVariable Long id) {
        VideoPromptVO prompt = videoPromptService.getPromptById(id);
        if (prompt == null) {
            return Result.error("模板不存在");
        }
        return Result.success(prompt);
    }

    // ==================== 视频生成相关接口 ====================

    /**
     * 生成视频
     * 上传图片+选择模板，异步生成视频
     */
    @PostMapping(value = "/generate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "生成视频", description = "上传换色后的图片，选择视频模板，生成展示视频。返回生成记录，需轮询状态获取结果")
    public Result<VideoGenerationVO> generateVideo(
            @Parameter(description = "图片文件", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "模板ID", required = true)
            @RequestParam("promptId") Long promptId,
            @Parameter(description = "自定义提示词（可选）")
            @RequestParam(value = "customPrompt", required = false) String customPrompt,
            @Parameter(description = "分辨率：720p/1080p（可选）")
            @RequestParam(value = "resolution", required = false) String resolution,
            @Parameter(description = "视频时长：5/10秒（可选）")
            @RequestParam(value = "duration", required = false) Integer duration) {

        log.info("收到视频生成请求，文件名: {}, 模板ID: {}", file.getOriginalFilename(), promptId);

        VideoGenerateRequestDTO request = VideoGenerateRequestDTO.builder()
                .promptId(promptId)
                .customPrompt(customPrompt)
                .resolution(resolution)
                .duration(duration)
                .build();

        VideoGenerationVO result = videoGenerationService.generateVideo(file, request);
        return Result.success(result);
    }

    /**
     * 查询视频生成状态
     */
    @GetMapping("/status/{id}")
    @Operation(summary = "查询视频生成状态", description = "根据生成记录ID查询视频生成进度和结果")
    public Result<VideoGenerationVO> getGenerationStatus(
            @Parameter(description = "生成记录ID", required = true)
            @PathVariable Long id) {
        VideoGenerationVO result = videoGenerationService.getGenerationStatus(id);
        return Result.success(result);
    }

    /**
     * 获取用户视频生成历史
     */
    @GetMapping("/history")
    @Operation(summary = "获取视频生成历史", description = "获取当前用户的视频生成历史记录")
    public Result<Page<VideoGenerationVO>> getGenerationHistory(
            @Parameter(description = "页码，默认1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10")
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<VideoGenerationVO> result = videoGenerationService.getUserGenerationHistory(page, pageSize);
        return Result.success(result);
    }

    /**
     * 删除视频生成记录
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除视频生成记录", description = "删除用户的视频生成记录（逻辑删除）")
    public Result<Void> deleteGeneration(
            @Parameter(description = "生成记录ID", required = true)
            @PathVariable Long id) {
        videoGenerationService.deleteGeneration(id);
        return Result.success();
    }
}

