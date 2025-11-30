package com.cwsynth.carwrapsynthboot.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 视频提示词模板VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "视频提示词模板VO")
public class VideoPromptVO {

    @Schema(description = "模板ID")
    private Long id;

    @Schema(description = "模板名称")
    private String promptName;

    @Schema(description = "提示词文本")
    private String promptText;

    @Schema(description = "分辨率：720p/1080p")
    private String resolution;

    @Schema(description = "视频时长（秒）：5/10")
    private Integer duration;

    @Schema(description = "镜头是否固定：0-否，1-是")
    private Integer cameraFixed;

    @Schema(description = "是否添加水印：0-否，1-是")
    private Integer watermark;

    @Schema(description = "预览图URL")
    private String previewImage;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "是否热门：0-否，1-是")
    private Integer isHot;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

