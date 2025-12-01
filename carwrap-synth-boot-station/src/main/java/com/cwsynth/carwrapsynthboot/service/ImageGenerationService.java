package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.entity.ImageGeneration;
import com.cwsynth.carwrapsynthboot.mapper.ImageGenerationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 图片生成历史管理服务类（Station管理端）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageGenerationService {

    private final ImageGenerationMapper imageGenerationMapper;

    /**
     * 获取所有图片生成历史（分页）
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param operationType 操作类型过滤：null-全部，0-换色，1-贴图
     * @return 分页数据
     */
    public Page<ImageGeneration> getAllHistory(Integer pageNum, Integer pageSize, Integer operationType) {
        log.info("获取所有图片生成历史，页码: {}, 每页数量: {}, 操作类型: {}", pageNum, pageSize, operationType);
        
        Page<ImageGeneration> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ImageGeneration> wrapper = new LambdaQueryWrapper<>();
        
        if (operationType != null) {
            wrapper.eq(ImageGeneration::getOperationType, operationType);
        }
        wrapper.orderByDesc(ImageGeneration::getCreateTime);
        
        return imageGenerationMapper.selectPage(page, wrapper);
    }

    /**
     * 获取特定用户的历史记录（分页）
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
     * 删除历史记录
     *
     * @param id 记录ID
     * @return 成功返回true
     */
    public boolean deleteHistory(Long id) {
        log.info("删除历史记录，记录ID: {}", id);
        return imageGenerationMapper.deleteById(id) > 0;
    }

    /**
     * 清空特定用户的所有历史记录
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
     * 清空所有历史记录
     *
     * @return 删除的记录数
     */
    public int clearAllHistory() {
        log.warn("清空所有历史记录！");
        
        LambdaQueryWrapper<ImageGeneration> wrapper = new LambdaQueryWrapper<>();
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
     * 获取统计信息
     *
     * @return 总记录数
     */
    public long getTotalCount() {
        return imageGenerationMapper.selectCount(new LambdaQueryWrapper<>());
    }

    /**
     * 获取按操作类型的统计
     *
     * @param operationType 操作类型：0-换色，1-贴图
     * @return 数量
     */
    public long countByOperationType(Integer operationType) {
        LambdaQueryWrapper<ImageGeneration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ImageGeneration::getOperationType, operationType);
        
        return imageGenerationMapper.selectCount(wrapper);
    }
}
