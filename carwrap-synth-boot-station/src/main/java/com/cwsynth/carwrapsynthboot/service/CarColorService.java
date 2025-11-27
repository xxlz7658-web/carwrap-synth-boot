package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.dto.CarColorSaveDTO;
import com.cwsynth.carwrapsynthboot.entity.CarColor;
import com.cwsynth.carwrapsynthboot.mapper.CarColorMapper;
import com.cwsynth.carwrapsynthboot.vo.CarColorVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 颜色服务类（管理后台）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarColorService {

    private final CarColorMapper carColorMapper;

    /**
     * 分页查询颜色列表
     *
     * @param page    页码
     * @param size    每页大小
     * @param keyword 关键字（颜色名称）
     * @param status  状态
     * @return 分页结果
     */
    public Page<CarColorVO> getColorList(Integer page, Integer size, String keyword, Integer status) {
        log.info("分页查询颜色列表，page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);

        Page<CarColor> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<CarColor> wrapper = new LambdaQueryWrapper<>();

        // 关键字搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.like(CarColor::getColorName, keyword)
                    .or()
                    .like(CarColor::getColorDescription, keyword);
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(CarColor::getStatus, status);
        }

        // 排序
        wrapper.orderByAsc(CarColor::getSortOrder)
                .orderByDesc(CarColor::getCreateTime);

        Page<CarColor> colorPage = carColorMapper.selectPage(pageParam, wrapper);

        // 转换为VO
        Page<CarColorVO> voPage = new Page<>(colorPage.getCurrent(), colorPage.getSize(), colorPage.getTotal());
        voPage.setRecords(
                colorPage.getRecords().stream().map(color -> {
                    CarColorVO vo = new CarColorVO();
                    BeanUtils.copyProperties(color, vo);
                    return vo;
                }).toList()
        );

        return voPage;
    }

    /**
     * 根据ID获取颜色
     *
     * @param id 颜色ID
     * @return 颜色信息
     */
    public CarColorVO getColorById(Long id) {
        log.info("获取颜色详情，id: {}", id);

        CarColor color = carColorMapper.selectById(id);
        if (color == null) {
            return null;
        }

        CarColorVO vo = new CarColorVO();
        BeanUtils.copyProperties(color, vo);
        return vo;
    }

    /**
     * 保存颜色（新增或编辑）
     *
     * @param dto 颜色DTO
     */
    public void saveColor(CarColorSaveDTO dto) {
        log.info("保存颜色，dto: {}", dto);

        CarColor color = new CarColor();
        BeanUtils.copyProperties(dto, color);

        // 设置默认值
        if (color.getIsHot() == null) {
            color.setIsHot(0);
        }
        if (color.getStatus() == null) {
            color.setStatus(1);
        }

        if (color.getId() == null) {
            // 新增
            carColorMapper.insert(color);
            log.info("新增颜色成功，id: {}", color.getId());
        } else {
            // 编辑
            carColorMapper.updateById(color);
            log.info("编辑颜色成功，id: {}", color.getId());
        }
    }

    /**
     * 删除颜色
     *
     * @param id 颜色ID
     */
    public void deleteColor(Long id) {
        log.info("删除颜色，id: {}", id);
        carColorMapper.deleteById(id);
    }

    /**
     * 更新颜色状态
     *
     * @param id     颜色ID
     * @param status 状态
     */
    public void updateStatus(Long id, Integer status) {
        log.info("更新颜色状态，id: {}, status: {}", id, status);

        CarColor color = new CarColor();
        color.setId(id);
        color.setStatus(status);
        carColorMapper.updateById(color);
    }

    /**
     * 设置热门
     *
     * @param id    颜色ID
     * @param isHot 是否热门
     */
    public void updateHot(Long id, Integer isHot) {
        log.info("设置热门，id: {}, isHot: {}", id, isHot);

        CarColor color = new CarColor();
        color.setId(id);
        color.setIsHot(isHot);
        carColorMapper.updateById(color);
    }

    /**
     * 批量删除
     *
     * @param ids 颜色ID列表
     */
    public void batchDelete(java.util.List<Long> ids) {
        log.info("批量删除颜色，ids: {}", ids);
        carColorMapper.deleteBatchIds(ids);
    }

    /**
     * 获取所有颜色（不分页，用于下拉选择）
     *
     * @return 颜色列表
     */
    public java.util.List<CarColorVO> getAllColors() {
        log.info("获取所有颜色");

        LambdaQueryWrapper<CarColor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CarColor::getStatus, 1)
                .orderByAsc(CarColor::getSortOrder);

        return carColorMapper.selectList(wrapper).stream()
                .map(color -> {
                    CarColorVO vo = new CarColorVO();
                    BeanUtils.copyProperties(color, vo);
                    return vo;
                }).toList();
    }
}

