package com.cwsynth.carwrapsynthboot.controller;

import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.entity.TexturePosition;
import com.cwsynth.carwrapsynthboot.service.TexturePositionService;
import com.cwsynth.carwrapsynthboot.vo.TexturePositionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 贴图位置控制器（小程序端）
 */
@Slf4j
@RestController
@RequestMapping("/api/position")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class TexturePositionController {

    private final TexturePositionService texturePositionService;

    /**
     * 获取位置列表
     *
     * @param isHot 是否热门（可选）
     * @return 位置列表
     */
    @GetMapping("/list")
    public Result<List<TexturePositionVO>> getPositionList(@RequestParam(required = false) Integer isHot) {
        log.info("获取位置列表，isHot: {}", isHot);
        
        List<TexturePositionVO> list = texturePositionService.getPositionList(isHot);
        
        return Result.success(list);
    }

    /**
     * 获取热门位置列表
     *
     * @return 热门位置列表
     */
    @GetMapping("/hot")
    public Result<List<TexturePositionVO>> getHotPositions() {
        log.info("获取热门位置列表");
        
        List<TexturePositionVO> list = texturePositionService.getPositionList(1);
        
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
        
        TexturePosition position = texturePositionService.getPositionById(id);
        
        if (position == null) {
            return Result.error("位置不存在");
        }
        
        TexturePositionVO vo = new TexturePositionVO();
        BeanUtils.copyProperties(position, vo);
        
        return Result.success(vo);
    }
}

