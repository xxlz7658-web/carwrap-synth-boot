package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.entity.ImageGeneration;
import com.cwsynth.carwrapsynthboot.mapper.ImageGenerationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 图片生成历史服务类（App端）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageGenerationService {

    private final ImageGenerationMapper imageGenerationMapper;

    /**
     * 保存图片生成记录
     *
     * @param imageGeneration 生成记录
     * @return 成功返回true
     */
    public boolean saveGeneration(ImageGeneration imageGeneration) {
        log.info("保存图片生成记录，用户ID: {}, 操作类型: {}", imageGeneration.getUserId(), imageGeneration.getOperationType());
        imageGeneration.setCreateTime(LocalDateTime.now());
        return imageGenerationMapper.insert(imageGeneration) > 0;
    }

    /**
     * 获取用户的图片生成历史（分页）
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页数据
     */
    public Page<ImageGeneration> getUserHistory(Long userId, Integer pageNum, Integer pageSize) {
        log.info("获取用户图片生成历史，用户ID: {}, 页码: {}, 每页数量: {}", userId, pageNum, pageSize);
        
        Page<ImageGeneration> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ImageGeneration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ImageGeneration::getUserId, userId)
               .orderByDesc(ImageGeneration::getCreateTime);
        
        return imageGenerationMapper.selectPage(page, wrapper);
    }

    /**
     * 获取用户的所有图片生成历史
     *
     * @param userId 用户ID
     * @return 历史记录列表
     */
    public List<ImageGeneration> getUserAllHistory(Long userId) {
        log.info("获取用户所有图片生成历史，用户ID: {}", userId);
        
        LambdaQueryWrapper<ImageGeneration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ImageGeneration::getUserId, userId)
               .orderByDesc(ImageGeneration::getCreateTime);
        
        return imageGenerationMapper.selectList(wrapper);
    }

    /**
     * 删除用户的单条历史记录
     *
     * @param id 记录ID
     * @param userId 用户ID（用于权限验证）
     * @return 成功返回true
     */
    public boolean deleteHistory(Long id, Long userId) {
        log.info("删除用户历史记录，记录ID: {}, 用户ID: {}", id, userId);
        
        ImageGeneration imageGeneration = imageGenerationMapper.selectById(id);
        if (imageGeneration == null || !imageGeneration.getUserId().equals(userId)) {
            log.warn("历史记录不存在或用户无权删除，记录ID: {}, 用户ID: {}", id, userId);
            return false;
        }
        
        return imageGenerationMapper.deleteById(id) > 0;
    }

    /**
     * 清空用户的所有历史记录
     *
     * @param userId 用户ID
     * @return 删除的记录数
     */
    public int clearUserHistory(Long userId) {
        log.info("清空用户所有历史记录，用户ID: {}", userId);
        
        LambdaQueryWrapper<ImageGeneration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ImageGeneration::getUserId, userId);
        
        return imageGenerationMapper.delete(wrapper);
    }

    /**
     * 获取记录详情
     *
     * @param id 记录ID
     * @return 记录信息
     */
    public ImageGeneration getHistoryDetail(Long id) {
        return imageGenerationMapper.selectById(id);
    }

    /**
     * 按操作类型统计用户历史
     *
     * @param userId 用户ID
     * @param operationType 操作类型：0-换色，1-贴图
     * @return 数量
     */
    public long countByOperationType(Long userId, Integer operationType) {
        LambdaQueryWrapper<ImageGeneration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ImageGeneration::getUserId, userId)
               .eq(ImageGeneration::getOperationType, operationType);
        
        return imageGenerationMapper.selectCount(wrapper);
    }
}
