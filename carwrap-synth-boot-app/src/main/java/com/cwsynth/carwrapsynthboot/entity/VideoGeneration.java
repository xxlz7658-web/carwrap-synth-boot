package com.cwsynth.carwrapsynthboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 视频生成记录实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("video_generation")
public class VideoGeneration {

    /**
     * 记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 使用的模板ID
     */
    @TableField("prompt_id")
    private Long promptId;

    /**
     * 豆包任务ID
     */
    @TableField("task_id")
    private String taskId;

    /**
     * 原始图片URL
     */
    @TableField("source_image")
    private String sourceImage;

    /**
     * 实际使用的提示词
     */
    @TableField("prompt_text")
    private String promptText;

    /**
     * 生成的视频URL
     */
    @TableField("video_url")
    private String videoUrl;

    /**
     * 视频缩略图URL
     */
    @TableField("thumbnail_url")
    private String thumbnailUrl;

    /**
     * 分辨率
     */
    @TableField("resolution")
    private String resolution;

    /**
     * 视频时长（秒）
     */
    @TableField("duration")
    private Integer duration;

    /**
     * 生成状态：0-处理中，1-成功，2-失败
     */
    @TableField("generation_status")
    private Integer generationStatus;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}

