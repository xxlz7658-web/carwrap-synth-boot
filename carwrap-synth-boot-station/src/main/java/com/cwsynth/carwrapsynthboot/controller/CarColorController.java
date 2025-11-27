package com.cwsynth.carwrapsynthboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.dto.CarColorSaveDTO;
import com.cwsynth.carwrapsynthboot.service.CarColorService;
import com.cwsynth.carwrapsynthboot.vo.CarColorVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 颜色管理控制器（管理后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/color")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CarColorController {

    private final CarColorService carColorService;

    /**
     * 分页查询颜色列表
     *
     * @param page    页码
     * @param size    每页大小
     * @param keyword 关键字
     * @param status  状态
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result<Page<CarColorVO>> getColorList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        log.info("查询颜色列表，page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);
        Page<CarColorVO> pageResult = carColorService.getColorList(page, size, keyword, status);
        return Result.success(pageResult);
    }

    /**
     * 获取所有颜色（不分页）
     *
     * @return 颜色列表
     */
    @GetMapping("/all")
    public Result<List<CarColorVO>> getAllColors() {
        log.info("获取所有颜色");
        List<CarColorVO> list = carColorService.getAllColors();
        return Result.success(list);
    }

    /**
     * 根据ID获取颜色详情
     *
     * @param id 颜色ID
     * @return 颜色详情
     */
    @GetMapping("/{id}")
    public Result<CarColorVO> getColorById(@PathVariable Long id) {
        log.info("获取颜色详情，id: {}", id);
        CarColorVO vo = carColorService.getColorById(id);
        if (vo == null) {
            return Result.error("颜色不存在");
        }
        return Result.success(vo);
    }

    /**
     * 保存颜色（新增或编辑）
     *
     * @param dto 颜色DTO
     * @return 保存结果
     */
    @PostMapping("/save")
    public Result<Void> saveColor(@RequestBody @Valid CarColorSaveDTO dto) {
        log.info("保存颜色，dto: {}", dto);
        carColorService.saveColor(dto);
        return Result.success(dto.getId() == null ? "新增成功" : "编辑成功", null);
    }

    /**
     * 删除颜色
     *
     * @param id 颜色ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteColor(@PathVariable Long id) {
        log.info("删除颜色，id: {}", id);
        carColorService.deleteColor(id);
        return Result.success("删除成功", null);
    }

    /**
     * 批量删除颜色
     *
     * @param ids 颜色ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        log.info("批量删除颜色，ids: {}", ids);
        carColorService.batchDelete(ids);
        return Result.success("批量删除成功", null);
    }

    /**
     * 更新颜色状态
     *
     * @param id     颜色ID
     * @param status 状态
     * @return 更新结果
     */
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("更新颜色状态，id: {}, status: {}", id, status);
        carColorService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    /**
     * 设置热门
     *
     * @param id    颜色ID
     * @param isHot 是否热门
     * @return 设置结果
     */
    @PutMapping("/hot/{id}")
    public Result<Void> updateHot(@PathVariable Long id, @RequestParam Integer isHot) {
        log.info("设置热门，id: {}, isHot: {}", id, isHot);
        carColorService.updateHot(id, isHot);
        return Result.success("设置成功", null);
    }
}

