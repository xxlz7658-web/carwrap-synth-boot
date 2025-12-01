package com.cwsynth.carwrapsynthboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.entity.ImageGeneration;
import com.cwsynth.carwrapsynthboot.service.ImageGenerationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 历史记录控制器（App端 - 用户查看和管理自己的历史）
 */
@Slf4j
@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class HistoryController {

    private final ImageGenerationService imageGenerationService;

    /**
     * 获取用户的图片生成历史（分页）
     * GET /api/history/page?pageNum=1&pageSize=10
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页历史记录
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> getUserHistory(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        // 从Session或Token中获取用户ID（这里需要根据实际认证方式调整）
        Long userId = 1L; // 示例：应从Authentication中获取真实用户ID

        log.info("获取用户历史记录，用户ID: {}, 页码: {}, 每页数量: {}", userId, pageNum, pageSize);

        try {
            Page<ImageGeneration> page = imageGenerationService.getUserHistory(userId, pageNum, pageSize);

            Map<String, Object> result = new HashMap<>();
            result.put("data", page.getRecords());
            result.put("total", page.getTotal());
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            result.put("pages", page.getPages());

            return Result.success(result);
        } catch (Exception e) {
            log.error("获取历史记录失败", e);
            return Result.error("获取历史记录失败");
        }
    }

    /**
     * 删除单条历史记录
     * DELETE /api/history/1
     *
     * @param id 历史记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteHistory(@PathVariable Long id) {
        // 从Session或Token中获取用户ID
        Long userId = 1L; // 示例：应从Authentication中获取真实用户ID

        log.info("删除历史记录，ID: {}, 用户ID: {}", id, userId);

        try {
            boolean success = imageGenerationService.deleteHistory(id, userId);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败，记录不存在或无权限");
            }
        } catch (Exception e) {
            log.error("删除历史记录失败", e);
            return Result.error("删除失败");
        }
    }

    /**
     * 清空所有历史记录
     * DELETE /api/history/clear-all
     *
     * @return 操作结果
     */
    @DeleteMapping("/clear-all")
    public Result<String> clearAllHistory() {
        // 从Session或Token中获取用户ID
        Long userId = 1L; // 示例：应从Authentication中获取真实用户ID

        log.info("清空用户所有历史记录，用户ID: {}", userId);

        try {
            int count = imageGenerationService.clearUserHistory(userId);
            return Result.success("已清空 " + count + " 条历史记录");
        } catch (Exception e) {
            log.error("清空历史记录失败", e);
            return Result.error("清空失败");
        }
    }

    /**
     * 获取历史记录详情
     * GET /api/history/detail/1
     *
     * @param id 历史记录ID
     * @return 记录详情
     */
    @GetMapping("/detail/{id}")
    public Result<ImageGeneration> getHistoryDetail(@PathVariable Long id) {
        log.info("获取历史记录详情，ID: {}", id);

        try {
            ImageGeneration history = imageGenerationService.getHistoryDetail(id);
            if (history != null) {
                return Result.success(history);
            } else {
                return Result.error("记录不存在");
            }
        } catch (Exception e) {
            log.error("获取历史记录详情失败", e);
            return Result.error("获取失败");
        }
    }

    /**
     * 获取用户历史统计信息
     * GET /api/history/stats
     *
     * @return 统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getHistoryStats() {
        // 从Session或Token中获取用户ID
        Long userId = 1L; // 示例：应从Authentication中获取真实用户ID

        log.info("获取用户历史统计，用户ID: {}", userId);

        try {
            long recolorCount = imageGenerationService.countByOperationType(userId, 0);
            long textureCount = imageGenerationService.countByOperationType(userId, 1);

            Map<String, Object> stats = new HashMap<>();
            stats.put("recolorCount", recolorCount);
            stats.put("textureCount", textureCount);
            stats.put("totalCount", recolorCount + textureCount);

            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取统计信息失败", e);
            return Result.error("获取失败");
        }
    }
}
