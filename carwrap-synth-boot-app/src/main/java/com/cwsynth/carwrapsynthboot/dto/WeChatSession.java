package com.cwsynth.carwrapsynthboot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 微信会话信息DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeChatSession {

    /**
     * 微信openid
     */
    private String openid;

    /**
     * 会话密钥
     */
    private String sessionKey;

    /**
     * 用户在开放平台的唯一标识符（如果有）
     */
    private String unionid;

    /**
     * 错误码
     */
    private Integer errcode;

    /**
     * 错误信息
     */
    private String errmsg;
}

