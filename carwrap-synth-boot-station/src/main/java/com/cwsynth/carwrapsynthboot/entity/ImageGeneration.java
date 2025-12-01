package com.cwsynth.carwrapsynthboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 图片生成历史记录实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("image_generation")
public class ImageGeneration {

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
     * 使用的颜色ID
     */
    @TableField("color_id")
    private Long colorId;

    /**
     * 使用的位置ID
     */
    @TableField("position_id")
    private Long positionId;

    /**
     * 原始图片URL
     */
    @TableField("source_image")
    private String sourceImage;

    /**
     * 生成的图片URL
     */
    @TableField("result_image")
    private String resultImage;

    /**
     * 操作类型：0-换色，1-贴图
     */
    @TableField("operation_type")
    private Integer operationType;

    /**
     * 颜色名称
     */
    @TableField("color_name")
    private String colorName;

    /**
     * 位置名称
     */
    @TableField("position_name")
    private String positionName;

    /**
     * 贴图图案URL（仅贴图类型）
     */
    @TableField("texture_image")
    private String textureImage;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
