package com.cwsynth.carwrapsynthboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 车衣颜色实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("car_color")
public class CarColor {

    /**
     * 颜色ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 颜色名称
     */
    @TableField("color_name")
    private String colorName;

    /**
     * 颜色代码（HEX/RGB）
     */
    @TableField("color_code")
    private String colorCode;

    /**
     * 颜色描述（用于AI生成）
     */
    @TableField("color_description")
    private String colorDescription;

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

