package com.cwsynth.carwrapsynthboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 视频描述模板实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("video_prompt")
public class VideoPrompt {

    /**
     * 模板ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模板名称
     */
    @TableField("prompt_name")
    private String promptName;

    /**
     * 提示词文本（用于AI生成）
     */
    @TableField("prompt_text")
    private String promptText;

    /**
     * 分辨率：720p/1080p
     */
    @TableField("resolution")
    private String resolution;

    /**
     * 视频时长（秒）：5/10
     */
    @TableField("duration")
    private Integer duration;

    /**
     * 镜头是否固定：0-否，1-是
     */
    @TableField("camera_fixed")
    private Integer cameraFixed;

    /**
     * 是否添加水印：0-否，1-是
     */
    @TableField("watermark")
    private Integer watermark;

    /**
     * 预览图URL
     */
    @TableField("preview_image")
    private String previewImage;

    /**
     * 排序序号
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 是否热门：0-否，1-是
     */
    @TableField("is_hot")
    private Integer isHot;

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
     * 状态：0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}

