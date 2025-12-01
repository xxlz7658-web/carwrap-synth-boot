package com.cwsynth.carwrapsynthboot.service;

import com.cwsynth.carwrapsynthboot.dto.WeChatSession;
import com.cwsynth.carwrapsynthboot.entity.User;
import com.cwsynth.carwrapsynthboot.exception.BusinessException;
import com.cwsynth.carwrapsynthboot.mapper.UserMapper;
import com.cwsynth.carwrapsynthboot.utils.JwtUtil;
import com.cwsynth.carwrapsynthboot.vo.UserInfoVO;
import com.cwsynth.carwrapsynthboot.vo.UserLoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final WeChatService weChatService;
    private final SmsService smsService;
    private final JwtUtil jwtUtil;

    /**
     * 微信登录
     *
     * @param code     微信登录凭证
     * @param nickname 昵称（可选）
     * @param avatar   头像（可选）
     * @param gender   性别（可选）
     * @return UserLoginVO
     */
    public UserLoginVO wechatLogin(String code, String nickname, String avatar, Integer gender) {
        log.info("微信登录，code: {}", code);

        if (!StringUtils.hasText(code)) {
            throw new BusinessException("登录凭证不能为空");
        }

        // 调用微信接口获取openid
        WeChatSession session = weChatService.getOpenid(code);
        String openid = session.getOpenid();

        // 查询用户是否存在
        User user = userMapper.selectByOpenid(openid);

        if (user == null) {
            // 用户不存在，创建新用户
            user = User.builder()
                    .openid(openid)
                    .nickname(StringUtils.hasText(nickname) ? nickname : "微信用户")
                    .avatar(avatar)
                    .gender(gender != null ? gender : 0)
                    .status(1)
                    .build();

            userMapper.insert(user);
            log.info("创建新用户，userId: {}", user.getId());
        } else {
            // 用户已存在，更新用户信息（如果提供）
            boolean needUpdate = false;

            if (StringUtils.hasText(nickname) && !nickname.equals(user.getNickname())) {
                user.setNickname(nickname);
                needUpdate = true;
            }
            if (StringUtils.hasText(avatar) && !avatar.equals(user.getAvatar())) {
                user.setAvatar(avatar);
                needUpdate = true;
            }
            if (gender != null && !gender.equals(user.getGender())) {
                user.setGender(gender);
                needUpdate = true;
            }

            if (needUpdate) {
                userMapper.updateById(user);
                log.info("更新用户信息，userId: {}", user.getId());
            }
        }

        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId());

        // 构建返回结果
        return UserLoginVO.builder()
                .token(token)
                .userId(user.getId())
                .openid(user.getOpenid())
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .gender(user.getGender())
                .build();
    }

    /**
     * 手机号登录
     *
     * @param phone      手机号
     * @param verifyCode 验证码
     * @return UserLoginVO
     */
    public UserLoginVO phoneLogin(String phone, String verifyCode) {
        log.info("手机号登录，phone: {}", phone);

        if (!StringUtils.hasText(phone)) {
            throw new BusinessException("手机号不能为空");
        }
        if (!StringUtils.hasText(verifyCode)) {
            throw new BusinessException("验证码不能为空");
        }

        // 验证验证码
//        smsService.verifyCode(phone, verifyCode);

        // 查询用户是否存在
        User user = userMapper.selectByPhone(phone);

        if (user == null) {
            // 用户不存在，创建新用户
            user = User.builder()
                    .phone(phone)
                    .nickname("用户" + phone.substring(7))
                    .gender(0)
                    .status(1)
                    .build();

            try {
                userMapper.insert(user);
                log.info("创建新用户，userId: {}", user.getId());
            } catch (org.springframework.dao.DuplicateKeyException ex) {
                log.warn("并发创建用户出现唯一键冲突，重新查询 phone: {}", phone);
                user = userMapper.selectByPhone(phone);
            }
        }

        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId());

        // 构建返回结果
        return UserLoginVO.builder()
                .token(token)
                .userId(user.getId())
                .openid(user.getOpenid())
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .gender(user.getGender())
                .build();
    }

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return UserInfoVO
     */
    public UserInfoVO getUserInfo(Long userId) {
        log.info("获取用户信息，userId: {}", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 手机号脱敏处理
        String maskedPhone = maskPhone(user.getPhone());

        return UserInfoVO.builder()
                .id(user.getId())
                .phone(maskedPhone)
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .gender(user.getGender())
                .createTime(user.getCreateTime())
                .build();
    }

    /**
     * 更新用户信息
     *
     * @param userId   用户ID
     * @param nickname 昵称
     * @param avatar   头像
     * @param gender   性别
     */
    public void updateUserInfo(Long userId, String nickname, String avatar, Integer gender) {
        log.info("更新用户信息，userId: {}", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        boolean needUpdate = false;

        if (StringUtils.hasText(nickname)) {
            user.setNickname(nickname);
            needUpdate = true;
        }
        if (StringUtils.hasText(avatar)) {
            user.setAvatar(avatar);
            needUpdate = true;
        }
        if (gender != null) {
            user.setGender(gender);
            needUpdate = true;
        }

        if (needUpdate) {
            userMapper.updateById(user);
            log.info("用户信息更新成功");
        }
    }

    /**
     * 手机号脱敏
     */
    private String maskPhone(String phone) {
        if (!StringUtils.hasText(phone) || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}

