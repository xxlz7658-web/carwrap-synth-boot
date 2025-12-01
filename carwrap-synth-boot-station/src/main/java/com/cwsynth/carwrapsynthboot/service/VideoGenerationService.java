package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.entity.VideoGeneration;
import com.cwsynth.carwrapsynthboot.entity.VideoPrompt;
import com.cwsynth.carwrapsynthboot.mapper.VideoGenerationMapper;
import com.cwsynth.carwrapsynthboot.mapper.VideoPromptMapper;
import com.cwsynth.carwrapsynthboot.vo.VideoGenerationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 视频生成记录服务类（管理后台）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoGenerationService {

    private final VideoGenerationMapper videoGenerationMapper;
    private final VideoPromptMapper videoPromptMapper;

    /**
     * 分页查询视频生成记录
     *
     * @param page     页码
     * @param size     每页大小
     * @param userId   用户ID
     * @param promptId 模板ID
     * @param status   生成状态
     * @return 分页结果
     */
    public Page<VideoGenerationVO> getGenerationList(Integer page, Integer size, Long userId, Long promptId, Integer status) {
        log.info("分页查询视频生成记录，page: {}, size: {}, userId: {}, promptId: {}, status: {}",
                page, size, userId, promptId, status);

        Page<VideoGeneration> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<VideoGeneration> wrapper = new LambdaQueryWrapper<>();

        // 用户ID筛选
        if (userId != null) {
            wrapper.eq(VideoGeneration::getUserId, userId);
        }

        // 模板ID筛选
        if (promptId != null) {
            wrapper.eq(VideoGeneration::getPromptId, promptId);
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(VideoGeneration::getGenerationStatus, status);
        }

        // 排序（最新的在前）
        wrapper.orderByDesc(VideoGeneration::getCreateTime);

        Page<VideoGeneration> generationPage = videoGenerationMapper.selectPage(pageParam, wrapper);

        // 转换为VO
        Page<VideoGenerationVO> voPage = new Page<>(generationPage.getCurrent(), generationPage.getSize(), generationPage.getTotal());
        voPage.setRecords(
                generationPage.getRecords().stream().map(this::convertToVO).toList()
        );

        return voPage;
    }

    /**
     * 根据ID获取记录详情
     *
     * @param id 记录ID
     * @return 记录信息
     */
    public VideoGenerationVO getGenerationById(Long id) {
        log.info("获取视频生成记录详情，id: {}", id);

        VideoGeneration generation = videoGenerationMapper.selectById(id);
        if (generation == null) {
            return null;
        }

        return convertToVO(generation);
    }

    /**
     * 删除记录
     *
     * @param id 记录ID
     */
    public void deleteGeneration(Long id) {
        log.info("删除视频生成记录，id: {}", id);
        videoGenerationMapper.deleteById(id);
    }

    /**
     * 批量删除记录
     *
     * @param ids 记录ID列表
     */
    public void batchDelete(List<Long> ids) {
        log.info("批量删除视频生成记录，ids: {}", ids);
        videoGenerationMapper.deleteBatchIds(ids);
    }

    /**
     * 获取统计数据
     *
     * @return 统计数据
     */
    public Map<String, Object> getStatistics() {
        log.info("获取视频生成统计数据");

        Map<String, Object> stats = new HashMap<>();

        // 总数
        long total = videoGenerationMapper.selectCount(new LambdaQueryWrapper<>());
        stats.put("total", total);

        // 处理中数量
        long processing = videoGenerationMapper.selectCount(
                new LambdaQueryWrapper<VideoGeneration>().eq(VideoGeneration::getGenerationStatus, 0)
        );
        stats.put("processing", processing);

        // 成功数量
        long success = videoGenerationMapper.selectCount(
                new LambdaQueryWrapper<VideoGeneration>().eq(VideoGeneration::getGenerationStatus, 1)
        );
        stats.put("success", success);

        // 失败数量
        long failed = videoGenerationMapper.selectCount(
                new LambdaQueryWrapper<VideoGeneration>().eq(VideoGeneration::getGenerationStatus, 2)
        );
        stats.put("failed", failed);

        // 今日生成数量
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        long todayCount = videoGenerationMapper.selectCount(
                new LambdaQueryWrapper<VideoGeneration>().ge(VideoGeneration::getCreateTime, todayStart)
        );
        stats.put("todayCount", todayCount);

        // 成功率
        double successRate = total > 0 ? (double) success / total * 100 : 0;
        stats.put("successRate", String.format("%.2f", successRate));

        return stats;
    }

    /**
     * 转换为VO
     */
    private VideoGenerationVO convertToVO(VideoGeneration generation) {
        VideoGenerationVO vo = new VideoGenerationVO();
        BeanUtils.copyProperties(generation, vo);

        // 获取模板名称
        if (generation.getPromptId() != null) {
            VideoPrompt prompt = videoPromptMapper.selectById(generation.getPromptId());
            if (prompt != null) {
                vo.setPromptName(prompt.getPromptName());
            }
        }

        return vo;
    }
}

