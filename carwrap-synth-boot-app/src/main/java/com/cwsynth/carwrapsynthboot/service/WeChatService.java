package com.cwsynth.carwrapsynthboot.service;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.cwsynth.carwrapsynthboot.dto.WeChatSession;
import com.cwsynth.carwrapsynthboot.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信服务类
 */
@Slf4j
@Service
public class WeChatService {

    @Value("${wx.miniapp.appid}")
    private String appid;

    @Value("${wx.miniapp.secret}")
    private String secret;

    /**
     * 微信登录接口地址
     */
    private static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /**
     * 通过code获取openid
     *
     * @param code 微信登录凭证
     * @return WeChatSession
     */
    public WeChatSession getOpenid(String code) {
        log.info("调用微信登录接口，code: {}", code);

        // 构建请求参数
        Map<String, Object> params = new HashMap<>();
        params.put("appid", appid);
        params.put("secret", secret);
        params.put("js_code", code);
        params.put("grant_type", "authorization_code");

        try {
            // 发送GET请求
            String response = HttpUtil.get(WX_LOGIN_URL, params);
            log.info("微信接口返回：{}", response);

            // 解析响应
            WeChatSession session = JSONUtil.toBean(response, WeChatSession.class);

            // 检查是否有错误
            if (session.getErrcode() != null && session.getErrcode() != 0) {
                log.error("微信登录失败：errcode={}, errmsg={}", session.getErrcode(), session.getErrmsg());
                throw new BusinessException("微信登录失败：" + session.getErrmsg());
            }

            // 检查openid是否存在
            if (!StringUtils.hasText(session.getOpenid())) {
                log.error("微信登录失败：未获取到openid");
                throw new BusinessException("微信登录失败：未获取到openid");
            }

            log.info("微信登录成功，openid: {}", session.getOpenid());
            return session;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信接口异常：", e);
            throw new BusinessException("微信登录失败，请稍后重试");
        }
    }
}

