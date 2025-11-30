package com.cwsynth.carwrapsynthboot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 视频生成请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "视频生成请求DTO")
public class VideoGenerateRequestDTO {

    @NotNull(message = "模板ID不能为空")
    @Schema(description = "视频描述模板ID", required = true)
    private Long promptId;

    @Schema(description = "自定义提示词（可选，不传则使用模板默认提示词）")
    private String customPrompt;

    @Schema(description = "分辨率（可选，不传则使用模板默认值）：720p/1080p")
    private String resolution;

    @Schema(description = "视频时长（可选，不传则使用模板默认值）：5/10秒")
    private Integer duration;
}

