package com.cwsynth.carwrapsynthboot.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 视频生成记录VO（管理后台）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "视频生成记录VO")
public class VideoGenerationVO {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "用户昵称")
    private String userNickname;

    @Schema(description = "使用的模板ID")
    private Long promptId;

    @Schema(description = "模板名称")
    private String promptName;

    @Schema(description = "豆包任务ID")
    private String taskId;

    @Schema(description = "原始图片URL")
    private String sourceImage;

    @Schema(description = "实际使用的提示词")
    private String promptText;

    @Schema(description = "生成的视频URL")
    private String videoUrl;

    @Schema(description = "视频缩略图URL")
    private String thumbnailUrl;

    @Schema(description = "分辨率")
    private String resolution;

    @Schema(description = "视频时长（秒）")
    private Integer duration;

    @Schema(description = "生成状态：0-处理中，1-成功，2-失败")
    private Integer generationStatus;

    @Schema(description = "生成状态描述")
    private String statusDesc;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 获取状态描述
     */
    public String getStatusDesc() {
        if (generationStatus == null) {
            return "未知";
        }
        return switch (generationStatus) {
            case 0 -> "处理中";
            case 1 -> "成功";
            case 2 -> "失败";
            default -> "未知";
        };
    }
}

