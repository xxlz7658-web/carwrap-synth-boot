package com.cwsynth.carwrapsynthboot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 颜色保存DTO（管理后台）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarColorSaveDTO {

    /**
     * 颜色ID（更新时必填）
     */
    private Long id;

    /**
     * 颜色名称
     */
    @NotBlank(message = "颜色名称不能为空")
    private String colorName;

    /**
     * 颜色代码（HEX/RGB）
     */
    private String colorCode;

    /**
     * 颜色描述（用于AI生成）
     */
    @NotBlank(message = "颜色描述不能为空")
    private String colorDescription;

    /**
     * 预览图URL
     */
    private String previewImage;

    /**
     * 排序序号
     */
    @NotNull(message = "排序序号不能为空")
    private Integer sortOrder;

    /**
     * 是否热门：0-否，1-是
     */
    private Integer isHot;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
}

