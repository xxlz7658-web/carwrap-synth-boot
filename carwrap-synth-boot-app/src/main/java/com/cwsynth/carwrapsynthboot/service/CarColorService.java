package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cwsynth.carwrapsynthboot.entity.CarColor;
import com.cwsynth.carwrapsynthboot.mapper.CarColorMapper;
import com.cwsynth.carwrapsynthboot.vo.CarColorVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 颜色服务类（App端）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarColorService {

    private final CarColorMapper carColorMapper;

    /**
     * 获取颜色列表（仅返回启用的）
     *
     * @param isHot 是否只查询热门，null-全部
     * @return 颜色列表
     */
    public List<CarColorVO> getColorList(Integer isHot) {
        log.info("获取颜色列表，isHot: {}", isHot);

        LambdaQueryWrapper<CarColor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CarColor::getStatus, 1); // 只查询启用的
        if (isHot != null) {
            wrapper.eq(CarColor::getIsHot, isHot);
        }
        wrapper.orderByAsc(CarColor::getSortOrder);

        List<CarColor> list = carColorMapper.selectList(wrapper);

        return list.stream().map(color -> {
            CarColorVO vo = new CarColorVO();
            BeanUtils.copyProperties(color, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 根据ID获取颜色
     *
     * @param id 颜色ID
     * @return 颜色信息
     */
    public CarColor getColorById(Long id) {
        return carColorMapper.selectById(id);
    }
}

