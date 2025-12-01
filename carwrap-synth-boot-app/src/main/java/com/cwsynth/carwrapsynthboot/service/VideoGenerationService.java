package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.context.UserContext;
import com.cwsynth.carwrapsynthboot.dto.VideoGenerateRequestDTO;
import com.cwsynth.carwrapsynthboot.entity.VideoGeneration;
import com.cwsynth.carwrapsynthboot.entity.VideoPrompt;
import com.cwsynth.carwrapsynthboot.exception.BusinessException;
import com.cwsynth.carwrapsynthboot.mapper.VideoGenerationMapper;
import com.cwsynth.carwrapsynthboot.mapper.VideoPromptMapper;
import com.cwsynth.carwrapsynthboot.vo.VideoGenerationVO;
import com.cwsynth.carwrapsynthboot.vo.VideoPromptVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 视频生成服务（App端）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoGenerationService {

    private final VideoGenerationMapper videoGenerationMapper;
    private final VideoPromptMapper videoPromptMapper;
    private final DoubaoVideoService doubaoVideoService;
    private final MinioService minioService;

    /**
     * 生成视频（异步）
     *
     * @param imageFile 原始图片
     * @param request   请求参数
     * @return 视频生成记录
     */
    public VideoGenerationVO generateVideo(MultipartFile imageFile, VideoGenerateRequestDTO request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        log.info("开始生成视频，用户ID: {}, 模板ID: {}", userId, request.getPromptId());

        // 1. 获取模板信息
        VideoPrompt prompt = videoPromptMapper.selectById(request.getPromptId());
        if (prompt == null || prompt.getDeleted() == 1 || prompt.getStatus() == 0) {
            throw new BusinessException("视频模板不存在或已禁用");
        }

        VideoGeneration generation = null;
        try {
            // 2. 上传原图到MinIO
            File tempFile = File.createTempFile("video_source_", ".jpg");
            imageFile.transferTo(tempFile);
            String sourceImageUrl = minioService.uploadFile(tempFile, "video_source/" + System.currentTimeMillis() + ".jpg");

            // 3. 确定实际使用的参数
            String actualPrompt = request.getCustomPrompt() != null && !request.getCustomPrompt().isEmpty()
                    ? request.getCustomPrompt() : prompt.getPromptText();
            String actualResolution = request.getResolution() != null && !request.getResolution().isEmpty()
                    ? request.getResolution() : prompt.getResolution();
            Integer actualDuration = request.getDuration() != null
                    ? request.getDuration() : prompt.getDuration();

            // 先构建记录，无论是否成功都会保存
            generation = VideoGeneration.builder()
                    .userId(userId)
                    .promptId(request.getPromptId())
                    .sourceImage(sourceImageUrl)
                    .promptText(actualPrompt)
                    .resolution(actualResolution)
                    .duration(actualDuration)
                    .generationStatus(0) // 处理中
                    .build();

            // 4. 提交视频生成任务
            try {
                String taskId = doubaoVideoService.submitVideoTask(tempFile, actualPrompt, actualResolution, actualDuration);
                generation.setTaskId(taskId);
                
                // 保存生成记录
                videoGenerationMapper.insert(generation);

                // 清理临时文件
                if (!tempFile.delete()) {
                    log.warn("临时文件清理失败: {}", tempFile.getAbsolutePath());
                }

                // 5. 异步轮询任务状态
                asyncPollTaskStatus(generation.getId(), taskId);

            } catch (Exception e) {
                // 任务提交失败，保存失败记录
                log.error("提交视频生成任务失败", e);
                generation.setGenerationStatus(2); // 失败
                generation.setErrorMessage("提交任务失败: " + e.getMessage());
                videoGenerationMapper.insert(generation);
                throw e;
            }

            // 6. 返回结果
            return convertToVO(generation, prompt.getPromptName());

        } catch (Exception e) {
            log.error("生成视频失败", e);
            throw new BusinessException("生成视频失败: " + e.getMessage());
        }
    }

    /**
     * 异步轮询任务状态
     */
    @Async
    public void asyncPollTaskStatus(Long generationId, String taskId) {
        log.info("开始异步轮询视频任务状态，记录ID: {}, 任务ID: {}", generationId, taskId);

        int maxRetries = 60; // 最多轮询60次
        int retryInterval = 5000; // 每5秒轮询一次

        for (int i = 0; i < maxRetries; i++) {
            try {
                Thread.sleep(retryInterval);

                DoubaoVideoService.VideoTaskResult result = doubaoVideoService.queryTaskStatus(taskId);

                if (result.isCompleted()) {
                    VideoGeneration generation = videoGenerationMapper.selectById(generationId);
                    if (generation == null) {
                        log.warn("视频生成记录不存在: {}", generationId);
                        return;
                    }

                    if (result.isSucceeded()) {
                        // 下载视频并上传到MinIO
                        String videoUrl = doubaoVideoService.downloadAndUploadVideo(result.getVideoUrl());
                        generation.setVideoUrl(videoUrl);
                        generation.setThumbnailUrl(result.getCoverImageUrl());
                        generation.setGenerationStatus(1); // 成功
                        log.info("视频生成成功，记录ID: {}, 视频URL: {}", generationId, videoUrl);
                    } else {
                        generation.setGenerationStatus(2); // 失败
                        generation.setErrorMessage(result.getErrorMessage());
                        log.error("视频生成失败，记录ID: {}, 错误: {}", generationId, result.getErrorMessage());
                    }

                    videoGenerationMapper.updateById(generation);
                    return;
                }

                log.info("视频任务仍在处理中，记录ID: {}, 状态: {}", generationId, result.getStatus());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("轮询任务被中断", e);
                break;
            } catch (Exception e) {
                log.error("轮询任务状态失败", e);
            }
        }

        // 超时处理
        log.error("视频生成任务超时，记录ID: {}", generationId);
        VideoGeneration generation = videoGenerationMapper.selectById(generationId);
        if (generation != null && generation.getGenerationStatus() == 0) {
            generation.setGenerationStatus(2);
            generation.setErrorMessage("视频生成超时");
            videoGenerationMapper.updateById(generation);
        }
    }

    /**
     * 查询视频生成状态
     *
     * @param generationId 生成记录ID
     * @return 生成记录
     */
    public VideoGenerationVO getGenerationStatus(Long generationId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        VideoGeneration generation = videoGenerationMapper.selectById(generationId);
        if (generation == null || generation.getDeleted() == 1) {
            throw new BusinessException("视频生成记录不存在");
        }

        // 验证用户权限
        if (!generation.getUserId().equals(userId)) {
            throw new BusinessException("无权查看此记录");
        }

        // 获取模板名称
        String promptName = null;
        if (generation.getPromptId() != null) {
            VideoPrompt prompt = videoPromptMapper.selectById(generation.getPromptId());
            if (prompt != null) {
                promptName = prompt.getPromptName();
            }
        }

        return convertToVO(generation, promptName);
    }

    /**
     * 获取用户视频生成历史（分页）
     *
     * @param page     页码
     * @param pageSize 每页数量
     * @return 生成记录列表
     */
    public Page<VideoGenerationVO> getUserGenerationHistory(int page, int pageSize) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        log.info("获取用户视频生成历史，用户ID: {}, 页码: {}, 每页: {}", userId, page, pageSize);

        LambdaQueryWrapper<VideoGeneration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoGeneration::getUserId, userId)
                .orderByDesc(VideoGeneration::getCreateTime);

        Page<VideoGeneration> pageParam = new Page<>(page, pageSize);
        Page<VideoGeneration> result = videoGenerationMapper.selectPage(pageParam, wrapper);

        // 转换为VO
        Page<VideoGenerationVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(generation -> {
            String promptName = null;
            if (generation.getPromptId() != null) {
                VideoPrompt prompt = videoPromptMapper.selectById(generation.getPromptId());
                if (prompt != null) {
                    promptName = prompt.getPromptName();
                }
            }
            return convertToVO(generation, promptName);
        }).collect(Collectors.toList()));

        return voPage;
    }

    /**
     * 删除视频生成记录
     *
     * @param generationId 记录ID
     */
    public void deleteGeneration(Long generationId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        VideoGeneration generation = videoGenerationMapper.selectById(generationId);
        if (generation == null || generation.getDeleted() == 1) {
            throw new BusinessException("记录不存在");
        }

        if (!generation.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此记录");
        }

        generation.setDeleted(1);
        videoGenerationMapper.updateById(generation);
        log.info("删除视频生成记录成功，记录ID: {}", generationId);
    }

    /**
     * 转换为VO
     */
    private VideoGenerationVO convertToVO(VideoGeneration generation, String promptName) {
        VideoGenerationVO vo = new VideoGenerationVO();
        BeanUtils.copyProperties(generation, vo);
        vo.setPromptName(promptName);
        return vo;
    }
}

