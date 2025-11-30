package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cwsynth.carwrapsynthboot.entity.VideoPrompt;
import com.cwsynth.carwrapsynthboot.mapper.VideoPromptMapper;
import com.cwsynth.carwrapsynthboot.vo.VideoPromptVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 视频提示词模板服务（App端）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoPromptService {

    private final VideoPromptMapper videoPromptMapper;

    /**
     * 获取视频提示词模板列表
     *
     * @param isHot 是否热门（null表示全部）
     * @return 模板列表
     */
    public List<VideoPromptVO> getPromptList(Integer isHot) {
        log.info("获取视频提示词模板列表，isHot: {}", isHot);

        LambdaQueryWrapper<VideoPrompt> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoPrompt::getStatus, 1); // 只查询启用的

        if (isHot != null) {
            wrapper.eq(VideoPrompt::getIsHot, isHot);
        }

        wrapper.orderByAsc(VideoPrompt::getSortOrder);

        List<VideoPrompt> list = videoPromptMapper.selectList(wrapper);

        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 根据ID获取模板详情
     *
     * @param id 模板ID
     * @return 模板详情
     */
    public VideoPromptVO getPromptById(Long id) {
        log.info("获取视频提示词模板详情，id: {}", id);

        VideoPrompt prompt = videoPromptMapper.selectById(id);
        if (prompt == null || prompt.getDeleted() == 1 || prompt.getStatus() == 0) {
            return null;
        }

        return convertToVO(prompt);
    }

    /**
     * 获取热门模板列表
     *
     * @return 热门模板列表
     */
    public List<VideoPromptVO> getHotPrompts() {
        return getPromptList(1);
    }

    /**
     * 转换为VO
     */
    private VideoPromptVO convertToVO(VideoPrompt prompt) {
        VideoPromptVO vo = new VideoPromptVO();
        BeanUtils.copyProperties(prompt, vo);
        return vo;
    }
}

