package com.cwsynth.carwrapsynthboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 车衣配色实体类
 */
@Data
@TableName("car_wrap_color")
public class CarWrapColor {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 颜色名称（如：红色、蓝色）
     */
    private String colorName;
    
    /**
     * 颜色代码（如：#FF0000）
     */
    private String colorCode;
    
    /**
     * HSV色相偏移（0.0-1.0）
     */
    private Float hueShift;
    
    /**
     * HSV饱和度倍数
     */
    private Float saturationMul;
    
    /**
     * HSV明度倍数
     */
    private Float valueMul;
    
    /**
     * 预览图URL
     */
    private String previewImageUrl;
    
    /**
     * 排序序号
     */
    private Integer sortOrder;
    
    /**
     * 是否启用（1=启用，0=禁用）
     */
    private Integer isEnabled;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}

