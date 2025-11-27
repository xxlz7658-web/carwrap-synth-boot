package com.cwsynth.carwrapsynthboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.dto.TexturePositionSaveDTO;
import com.cwsynth.carwrapsynthboot.service.TexturePositionService;
import com.cwsynth.carwrapsynthboot.vo.TexturePositionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 贴图位置管理控制器（管理后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/position")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class TexturePositionController {

    private final TexturePositionService texturePositionService;

    /**
     * 分页查询位置列表
     *
     * @param page    页码
     * @param size    每页数量
     * @param keyword 关键词
     * @param status  状态
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result<IPage<TexturePositionVO>> getPositionList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        
        log.info("分页查询位置列表，page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);
        
        IPage<TexturePositionVO> result = texturePositionService.getPositionList(page, size, keyword, status);
        
        return Result.success(result);
    }

    /**
     * 获取所有位置（不分页）
     *
     * @return 位置列表
     */
    @GetMapping("/all")
    public Result<List<TexturePositionVO>> getAllPositions() {
        log.info("获取所有位置");
        
        List<TexturePositionVO> list = texturePositionService.getAllPositions();
        
        return Result.success(list);
    }

    /**
     * 根据ID获取位置详情
     *
     * @param id 位置ID
     * @return 位置详情
     */
    @GetMapping("/{id}")
    public Result<TexturePositionVO> getPositionById(@PathVariable Long id) {
        log.info("根据ID获取位置详情，id: {}", id);
        
        TexturePositionVO vo = texturePositionService.getPositionById(id);
        
        if (vo == null) {
            return Result.error("位置不存在");
        }
        
        return Result.success(vo);
    }

    /**
     * 保存位置（新增或编辑）
     *
     * @param dto 位置DTO
     * @return 操作结果
     */
    @PostMapping("/save")
    public Result<String> savePosition(@Validated @RequestBody TexturePositionSaveDTO dto) {
        log.info("保存位置，dto: {}", dto);
        
        boolean success = texturePositionService.savePosition(dto);
        
        if (success) {
            return Result.success(dto.getId() == null ? "新增成功" : "编辑成功");
        } else {
            return Result.error(dto.getId() == null ? "新增失败" : "编辑失败");
        }
    }

    /**
     * 删除位置
     *
     * @param id 位置ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<String> deletePosition(@PathVariable Long id) {
        log.info("删除位置，id: {}", id);
        
        boolean success = texturePositionService.deletePosition(id);
        
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 批量删除位置
     *
     * @param ids 位置ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result<String> batchDelete(@RequestBody List<Long> ids) {
        log.info("批量删除位置，ids: {}", ids);
        
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的位置");
        }
        
        boolean success = texturePositionService.batchDelete(ids);
        
        if (success) {
            return Result.success("批量删除成功");
        } else {
            return Result.error("批量删除失败");
        }
    }

    /**
     * 更新位置状态
     *
     * @param id     位置ID
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("更新位置状态，id: {}, status: {}", id, status);
        
        if (status == null || (status != 0 && status != 1)) {
            return Result.error("状态参数错误");
        }
        
        boolean success = texturePositionService.updateStatus(id, status);
        
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    /**
     * 设置位置热门状态
     *
     * @param id    位置ID
     * @param isHot 是否热门
     * @return 操作结果
     */
    @PutMapping("/hot/{id}")
    public Result<String> updateHot(@PathVariable Long id, @RequestParam Integer isHot) {
        log.info("设置位置热门状态，id: {}, isHot: {}", id, isHot);
        
        if (isHot == null || (isHot != 0 && isHot != 1)) {
            return Result.error("热门参数错误");
        }
        
        boolean success = texturePositionService.updateHot(id, isHot);
        
        if (success) {
            return Result.success("热门状态设置成功");
        } else {
            return Result.error("热门状态设置失败");
        }
    }
}

