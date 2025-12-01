package com.cwsynth.carwrapsynthboot.controller;

import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.dto.SendSmsDTO;
import com.cwsynth.carwrapsynthboot.dto.UserLoginDTO;
import com.cwsynth.carwrapsynthboot.service.SmsService;
import com.cwsynth.carwrapsynthboot.service.UserService;
import com.cwsynth.carwrapsynthboot.vo.UserLoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final SmsService smsService;

    /**
     * 微信登录
     *
     * @param dto 登录参数
     * @return 登录结果
     */
    @PostMapping("/wechat/login")
    public Result<UserLoginVO> wechatLogin(@RequestBody @Valid UserLoginDTO dto) {
        log.info("微信登录接口调用，code: {}", dto.getCode());
        UserLoginVO vo = userService.wechatLogin(
                dto.getCode(),
                dto.getNickname(),
                dto.getAvatar(),
                dto.getGender()
        );
        return Result.success(vo);
    }

    /**
     * 发送验证码
     *
     * @param dto 手机号
     * @return 发送结果
     */
    @PostMapping("/phone/send-code")
    public Result<Void> sendCode(@RequestBody @Valid SendSmsDTO dto) {
        log.info("发送验证码接口调用，phone: {}", dto.getPhone());
//        smsService.sendVerifyCode(dto.getPhone());
        return Result.success("验证码发送成功", null);
    }

    /**
     * 手机号登录
     *
     * @param dto 登录参数
     * @return 登录结果
     */
    @PostMapping("/phone/login")
    public Result<UserLoginVO> phoneLogin(@RequestBody @Valid UserLoginDTO dto) {
        log.info("手机号登录接口调用，phone: {}", dto.getPhone());
        UserLoginVO vo = userService.phoneLogin(dto.getPhone(), dto.getVerifyCode());
        return Result.success(vo);
    }
}

