package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cwsynth.carwrapsynthboot.entity.TexturePosition;
import com.cwsynth.carwrapsynthboot.mapper.TexturePositionMapper;
import com.cwsynth.carwrapsynthboot.vo.TexturePositionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 贴图位置服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TexturePositionService {

    private final TexturePositionMapper texturePositionMapper;

    /**
     * 获取位置列表
     *
     * @param isHot 是否热门（null表示全部）
     * @return 位置列表
     */
    public List<TexturePositionVO> getPositionList(Integer isHot) {
        log.info("获取位置列表，isHot: {}", isHot);

        LambdaQueryWrapper<TexturePosition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TexturePosition::getStatus, 1); // 只查询启用的
        
        if (isHot != null) {
            wrapper.eq(TexturePosition::getIsHot, isHot);
        }
        
        wrapper.orderByAsc(TexturePosition::getSortOrder);

        List<TexturePosition> list = texturePositionMapper.selectList(wrapper);
        
        return list.stream().map(position -> {
            TexturePositionVO vo = new TexturePositionVO();
            BeanUtils.copyProperties(position, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 根据ID获取位置
     *
     * @param id 位置ID
     * @return 位置实体
     */
    public TexturePosition getPositionById(Long id) {
        log.info("根据ID获取位置，id: {}", id);
        
        LambdaQueryWrapper<TexturePosition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TexturePosition::getId, id)
               .eq(TexturePosition::getStatus, 1);
        
        return texturePositionMapper.selectOne(wrapper);
    }
}

