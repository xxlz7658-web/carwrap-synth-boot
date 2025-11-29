package com.cwsynth.carwrapsynthboot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 贴图位置保存DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TexturePositionSaveDTO {

    /**
     * 位置ID（编辑时必填）
     */
    private Long id;

    /**
     * 位置名称
     */
    @NotBlank(message = "位置名称不能为空")
    private String positionName;

    /**
     * 位置描述（用于AI生成）
     */
    @NotBlank(message = "位置描述不能为空")
    private String positionDescription;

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

