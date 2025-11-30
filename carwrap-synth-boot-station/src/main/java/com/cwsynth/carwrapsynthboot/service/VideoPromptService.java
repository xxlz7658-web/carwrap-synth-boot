package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.dto.VideoPromptSaveDTO;
import com.cwsynth.carwrapsynthboot.entity.VideoPrompt;
import com.cwsynth.carwrapsynthboot.mapper.VideoPromptMapper;
import com.cwsynth.carwrapsynthboot.vo.VideoPromptVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 视频提示词模板服务类（管理后台）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoPromptService {

    private final VideoPromptMapper videoPromptMapper;

    /**
     * 分页查询模板列表
     *
     * @param page    页码
     * @param size    每页大小
     * @param keyword 关键字（模板名称或提示词）
     * @param status  状态
     * @return 分页结果
     */
    public Page<VideoPromptVO> getPromptList(Integer page, Integer size, String keyword, Integer status) {
        log.info("分页查询视频模板列表，page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);

        Page<VideoPrompt> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<VideoPrompt> wrapper = new LambdaQueryWrapper<>();

        // 关键字搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.like(VideoPrompt::getPromptName, keyword)
                    .or()
                    .like(VideoPrompt::getPromptText, keyword);
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(VideoPrompt::getStatus, status);
        }

        // 排序
        wrapper.orderByAsc(VideoPrompt::getSortOrder)
                .orderByDesc(VideoPrompt::getCreateTime);

        Page<VideoPrompt> promptPage = videoPromptMapper.selectPage(pageParam, wrapper);

        // 转换为VO
        Page<VideoPromptVO> voPage = new Page<>(promptPage.getCurrent(), promptPage.getSize(), promptPage.getTotal());
        voPage.setRecords(
                promptPage.getRecords().stream().map(prompt -> {
                    VideoPromptVO vo = new VideoPromptVO();
                    BeanUtils.copyProperties(prompt, vo);
                    return vo;
                }).toList()
        );

        return voPage;
    }

    /**
     * 根据ID获取模板详情
     *
     * @param id 模板ID
     * @return 模板信息
     */
    public VideoPromptVO getPromptById(Long id) {
        log.info("获取视频模板详情，id: {}", id);

        VideoPrompt prompt = videoPromptMapper.selectById(id);
        if (prompt == null) {
            return null;
        }

        VideoPromptVO vo = new VideoPromptVO();
        BeanUtils.copyProperties(prompt, vo);
        return vo;
    }

    /**
     * 保存模板（新增或编辑）
     *
     * @param dto 模板DTO
     */
    public void savePrompt(VideoPromptSaveDTO dto) {
        log.info("保存视频模板，dto: {}", dto);

        VideoPrompt prompt = new VideoPrompt();
        BeanUtils.copyProperties(dto, prompt);

        // 设置默认值
        if (prompt.getResolution() == null || prompt.getResolution().isEmpty()) {
            prompt.setResolution("1080p");
        }
        if (prompt.getDuration() == null) {
            prompt.setDuration(5);
        }
        if (prompt.getCameraFixed() == null) {
            prompt.setCameraFixed(0);
        }
        if (prompt.getWatermark() == null) {
            prompt.setWatermark(1);
        }
        if (prompt.getSortOrder() == null) {
            prompt.setSortOrder(0);
        }
        if (prompt.getIsHot() == null) {
            prompt.setIsHot(0);
        }
        if (prompt.getStatus() == null) {
            prompt.setStatus(1);
        }

        if (prompt.getId() == null) {
            // 新增
            videoPromptMapper.insert(prompt);
            log.info("新增视频模板成功，id: {}", prompt.getId());
        } else {
            // 编辑
            videoPromptMapper.updateById(prompt);
            log.info("编辑视频模板成功，id: {}", prompt.getId());
        }
    }

    /**
     * 删除模板
     *
     * @param id 模板ID
     */
    public void deletePrompt(Long id) {
        log.info("删除视频模板，id: {}", id);
        videoPromptMapper.deleteById(id);
    }

    /**
     * 批量删除模板
     *
     * @param ids 模板ID列表
     */
    public void batchDelete(List<Long> ids) {
        log.info("批量删除视频模板，ids: {}", ids);
        videoPromptMapper.deleteBatchIds(ids);
    }

    /**
     * 更新模板状态
     *
     * @param id     模板ID
     * @param status 状态
     */
    public void updateStatus(Long id, Integer status) {
        log.info("更新视频模板状态，id: {}, status: {}", id, status);

        VideoPrompt prompt = new VideoPrompt();
        prompt.setId(id);
        prompt.setStatus(status);
        videoPromptMapper.updateById(prompt);
    }

    /**
     * 设置热门状态
     *
     * @param id    模板ID
     * @param isHot 是否热门
     */
    public void updateHot(Long id, Integer isHot) {
        log.info("设置视频模板热门状态，id: {}, isHot: {}", id, isHot);

        VideoPrompt prompt = new VideoPrompt();
        prompt.setId(id);
        prompt.setIsHot(isHot);
        videoPromptMapper.updateById(prompt);
    }

    /**
     * 获取所有模板（不分页，用于下拉选择）
     *
     * @return 模板列表
     */
    public List<VideoPromptVO> getAllPrompts() {
        log.info("获取所有视频模板");

        LambdaQueryWrapper<VideoPrompt> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoPrompt::getStatus, 1)
                .orderByAsc(VideoPrompt::getSortOrder);

        return videoPromptMapper.selectList(wrapper).stream()
                .map(prompt -> {
                    VideoPromptVO vo = new VideoPromptVO();
                    BeanUtils.copyProperties(prompt, vo);
                    return vo;
                }).toList();
    }

    /**
     * 更新排序
     *
     * @param id        模板ID
     * @param sortOrder 排序序号
     */
    public void updateSortOrder(Long id, Integer sortOrder) {
        log.info("更新视频模板排序，id: {}, sortOrder: {}", id, sortOrder);

        VideoPrompt prompt = new VideoPrompt();
        prompt.setId(id);
        prompt.setSortOrder(sortOrder);
        videoPromptMapper.updateById(prompt);
    }
}

