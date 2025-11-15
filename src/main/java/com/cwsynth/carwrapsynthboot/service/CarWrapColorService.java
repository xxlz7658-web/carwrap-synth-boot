package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cwsynth.carwrapsynthboot.entity.CarWrapColor;
import com.cwsynth.carwrapsynthboot.mapper.CarWrapColorMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车衣配色管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarWrapColorService {

    private final CarWrapColorMapper colorMapper;

    /**
     * 获取所有启用的配色列表
     */
    public List<CarWrapColor> getAllEnabledColors() {
        return colorMapper.selectList(
            new LambdaQueryWrapper<CarWrapColor>()
                .eq(CarWrapColor::getIsEnabled, 1)
                .orderByAsc(CarWrapColor::getSortOrder)
        );
    }

    /**
     * 根据颜色名称获取配色
     */
    public CarWrapColor getColorByName(String colorName) {
        return colorMapper.selectOne(
            new LambdaQueryWrapper<CarWrapColor>()
                .eq(CarWrapColor::getColorName, colorName)
                .eq(CarWrapColor::getIsEnabled, 1)
        );
    }

    /**
     * 添加新配色
     */
    public void addColor(CarWrapColor color) {
        colorMapper.insert(color);
        log.info("添加新配色: {}", color.getColorName());
    }

    /**
     * 更新配色
     */
    public void updateColor(CarWrapColor color) {
        colorMapper.updateById(color);
        log.info("更新配色: {}", color.getColorName());
    }

    /**
     * 删除配色
     */
    public void deleteColor(Long id) {
        colorMapper.deleteById(id);
        log.info("删除配色ID: {}", id);
    }
}

