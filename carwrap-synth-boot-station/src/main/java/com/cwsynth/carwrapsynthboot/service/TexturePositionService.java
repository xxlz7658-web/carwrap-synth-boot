package com.cwsynth.carwrapsynthboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.dto.TexturePositionSaveDTO;
import com.cwsynth.carwrapsynthboot.entity.TexturePosition;
import com.cwsynth.carwrapsynthboot.mapper.TexturePositionMapper;
import com.cwsynth.carwrapsynthboot.vo.TexturePositionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 贴图位置服务（管理后台）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TexturePositionService {

    private final TexturePositionMapper texturePositionMapper;

    /**
     * 分页查询位置列表
     *
     * @param page    页码
     * @param size    每页数量
     * @param keyword 关键词
     * @param status  状态
     * @return 分页结果
     */
    public IPage<TexturePositionVO> getPositionList(Integer page, Integer size, String keyword, Integer status) {
        log.info("分页查询位置列表，page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);

        Page<TexturePosition> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TexturePosition> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.like(TexturePosition::getPositionName, keyword)
                   .or()
                   .like(TexturePosition::getPositionDescription, keyword);
        }

        if (status != null) {
            wrapper.eq(TexturePosition::getStatus, status);
        }

        wrapper.orderByAsc(TexturePosition::getSortOrder)
               .orderByDesc(TexturePosition::getCreateTime);

        IPage<TexturePosition> positionPage = texturePositionMapper.selectPage(pageParam, wrapper);

        // 转换为VO
        IPage<TexturePositionVO> voPage = new Page<>(positionPage.getCurrent(), positionPage.getSize(), positionPage.getTotal());
        List<TexturePositionVO> voList = positionPage.getRecords().stream().map(position -> {
            TexturePositionVO vo = new TexturePositionVO();
            BeanUtils.copyProperties(position, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    /**
     * 获取所有位置（不分页）
     *
     * @return 位置列表
     */
    public List<TexturePositionVO> getAllPositions() {
        log.info("获取所有位置");

        LambdaQueryWrapper<TexturePosition> wrapper = new LambdaQueryWrapper<>();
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
     * @return 位置VO
     */
    public TexturePositionVO getPositionById(Long id) {
        log.info("根据ID获取位置，id: {}", id);

        TexturePosition position = texturePositionMapper.selectById(id);
        if (position == null) {
            return null;
        }

        TexturePositionVO vo = new TexturePositionVO();
        BeanUtils.copyProperties(position, vo);
        return vo;
    }

    /**
     * 保存位置（新增或编辑）
     *
     * @param dto 位置DTO
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean savePosition(TexturePositionSaveDTO dto) {
        log.info("保存位置，dto: {}", dto);

        TexturePosition position = new TexturePosition();
        BeanUtils.copyProperties(dto, position);

        // 设置默认值
        if (position.getIsHot() == null) {
            position.setIsHot(0);
        }
        if (position.getStatus() == null) {
            position.setStatus(1);
        }

        if (position.getId() == null) {
            // 新增
            return texturePositionMapper.insert(position) > 0;
        } else {
            // 编辑
            return texturePositionMapper.updateById(position) > 0;
        }
    }

    /**
     * 删除位置
     *
     * @param id 位置ID
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePosition(Long id) {
        log.info("删除位置，id: {}", id);
        return texturePositionMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除位置
     *
     * @param ids 位置ID列表
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDelete(List<Long> ids) {
        log.info("批量删除位置，ids: {}", ids);
        return texturePositionMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 更新位置状态
     *
     * @param id     位置ID
     * @param status 状态
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, Integer status) {
        log.info("更新位置状态，id: {}, status: {}", id, status);

        TexturePosition position = new TexturePosition();
        position.setId(id);
        position.setStatus(status);

        return texturePositionMapper.updateById(position) > 0;
    }

    /**
     * 设置位置热门状态
     *
     * @param id    位置ID
     * @param isHot 是否热门
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateHot(Long id, Integer isHot) {
        log.info("设置位置热门状态，id: {}, isHot: {}", id, isHot);

        TexturePosition position = new TexturePosition();
        position.setId(id);
        position.setIsHot(isHot);

        return texturePositionMapper.updateById(position) > 0;
    }
}

