package com.cwsynth.carwrapsynthboot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 视频提示词模板保存DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "视频提示词模板保存DTO")
public class VideoPromptSaveDTO {

    @Schema(description = "模板ID（编辑时必填，新增时不填）")
    private Long id;

    @NotBlank(message = "模板名称不能为空")
    @Size(max = 100, message = "模板名称最多100个字符")
    @Schema(description = "模板名称", required = true)
    private String promptName;

    @NotBlank(message = "提示词文本不能为空")
    @Schema(description = "提示词文本（用于AI生成视频）", required = true)
    private String promptText;

    @Schema(description = "分辨率：720p/1080p，默认1080p")
    private String resolution;

    @Schema(description = "视频时长（秒）：5/10，默认5")
    private Integer duration;

    @Schema(description = "镜头是否固定：0-否，1-是，默认0")
    private Integer cameraFixed;

    @Schema(description = "是否添加水印：0-否，1-是，默认1")
    private Integer watermark;

    @Schema(description = "预览图URL")
    private String previewImage;

    @Schema(description = "排序序号，默认0")
    private Integer sortOrder;

    @Schema(description = "是否热门：0-否，1-是，默认0")
    private Integer isHot;

    @Schema(description = "状态：0-禁用，1-启用，默认1")
    private Integer status;
}

