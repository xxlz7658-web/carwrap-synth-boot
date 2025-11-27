package com.cwsynth.carwrapsynthboot.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 颜色列表VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarColorVO {

    /**
     * 颜色ID
     */
    private Long id;

    /**
     * 颜色名称
     */
    private String colorName;

    /**
     * 颜色代码（HEX/RGB）
     */
    private String colorCode;

    /**
     * 颜色描述（用于AI生成）
     */
    private String colorDescription;

    /**
     * 预览图URL
     */
    private String previewImage;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 是否热门：0-否，1-是
     */
    private Integer isHot;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}

