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
 * 历史记录管理控制器（Station管理端 - 管理所有用户的历史）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/history")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class HistoryManageController {

    private final ImageGenerationService imageGenerationService;

    /**
     * 获取所有图片生成历史（分页）
     * GET /api/admin/history/all?pageNum=1&pageSize=10&operationType=0
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param operationType 操作类型过滤：null-全部，0-换色，1-贴图
     * @return 分页历史记录
     */
    @GetMapping("/all")
    public Result<Map<String, Object>> getAllHistory(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer operationType) {

        log.info("获取所有历史记录，页码: {}, 每页数量: {}, 操作类型: {}", pageNum, pageSize, operationType);

        try {
            Page<ImageGeneration> page = imageGenerationService.getAllHistory(pageNum, pageSize, operationType);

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
     * 获取特定用户的历史记录（分页）
     * GET /api/admin/history/user/1?pageNum=1&pageSize=10
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页历史记录
     */
    @GetMapping("/user/{userId}")
    public Result<Map<String, Object>> getUserHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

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
            log.error("获取用户历史记录失败", e);
            return Result.error("获取历史记录失败");
        }
    }

    /**
     * 删除单条历史记录
     * DELETE /api/admin/history/1
     *
     * @param id 历史记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteHistory(@PathVariable Long id) {
        log.info("删除历史记录，ID: {}", id);

        try {
            boolean success = imageGenerationService.deleteHistory(id);
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败，记录不存在");
            }
        } catch (Exception e) {
            log.error("删除历史记录失败", e);
            return Result.error("删除失败");
        }
    }

    /**
     * 清空特定用户的所有历史记录
     * DELETE /api/admin/history/user/1/clear
     *
     * @param userId 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/user/{userId}/clear")
    public Result<String> clearUserHistory(@PathVariable Long userId) {
        log.info("清空用户所有历史记录，用户ID: {}", userId);

        try {
            int count = imageGenerationService.clearUserHistory(userId);
            return Result.success("已清空 " + count + " 条历史记录");
        } catch (Exception e) {
            log.error("清空用户历史记录失败", e);
            return Result.error("清空失败");
        }
    }

    /**
     * 清空所有历史记录
     * DELETE /api/admin/history/clear-all
     *
     * @return 操作结果
     */
    @DeleteMapping("/clear-all")
    public Result<String> clearAllHistory() {
        log.warn("管理员清空所有历史记录！");

        try {
            int count = imageGenerationService.clearAllHistory();
            return Result.success("已清空 " + count + " 条历史记录");
        } catch (Exception e) {
            log.error("清空所有历史记录失败", e);
            return Result.error("清空失败");
        }
    }

    /**
     * 获取历史记录详情
     * GET /api/admin/history/detail/1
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
     * 获取统计信息
     * GET /api/admin/history/stats
     *
     * @return 统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        log.info("获取历史记录统计信息");

        try {
            long total = imageGenerationService.getTotalCount();
            long recolorCount = imageGenerationService.countByOperationType(0);
            long textureCount = imageGenerationService.countByOperationType(1);

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCount", total);
            stats.put("recolorCount", recolorCount);
            stats.put("textureCount", textureCount);

            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取统计信息失败", e);
            return Result.error("获取失败");
        }
    }
}
