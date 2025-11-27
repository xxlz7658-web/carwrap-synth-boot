package com.cwsynth.carwrapsynthboot.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 贴图位置VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TexturePositionVO {

    /**
     * 位置ID
     */
    private Long id;

    /**
     * 位置名称
     */
    private String positionName;

    /**
     * 位置描述
     */
    private String positionDescription;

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

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

