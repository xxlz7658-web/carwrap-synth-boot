package com.cwsynth.carwrapsynthboot.controller;

import com.cwsynth.carwrapsynthboot.common.Result;
import com.cwsynth.carwrapsynthboot.context.UserContext;
import com.cwsynth.carwrapsynthboot.dto.UserLoginDTO;
import com.cwsynth.carwrapsynthboot.service.UserService;
import com.cwsynth.carwrapsynthboot.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/info")
    public Result<UserInfoVO> getUserInfo() {
        Long userId = UserContext.getUserId();
        log.info("获取用户信息接口调用，userId: {}", userId);
        UserInfoVO vo = userService.getUserInfo(userId);
        return Result.success(vo);
    }

    /**
     * 更新用户信息
     *
     * @param dto 用户信息
     * @return 更新结果
     */
    @PutMapping("/info")
    public Result<Void> updateUserInfo(@RequestBody UserLoginDTO dto) {
        Long userId = UserContext.getUserId();
        log.info("更新用户信息接口调用，userId: {}", userId);
        userService.updateUserInfo(userId, dto.getNickname(), dto.getAvatar(), dto.getGender());
        return Result.success("更新成功", null);
    }
}

