package com.cwsynth.carwrapsynthboot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginDTO {

    /**
     * 微信登录凭证code（微信登录时必填）
     */
    private String code;

    /**
     * 手机号（手机号登录时必填）
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 验证码（手机号登录时必填）
     */
    private String verifyCode;

    /**
     * 昵称（可选）
     */
    private String nickname;

    /**
     * 头像URL（可选）
     */
    private String avatar;

    /**
     * 性别（可选）：0-未知，1-男，2-女
     */
    private Integer gender;
}

