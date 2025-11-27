package com.cwsynth.carwrapsynthboot.service;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.cwsynth.carwrapsynthboot.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 短信服务类
 */
@Slf4j
@Service
public class SmsService {

    @Value("${aliyun.sms.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.sms.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.sms.sign-name}")
    private String signName;

    @Value("${aliyun.sms.template-code}")
    private String templateCode;

    private final StringRedisTemplate redisTemplate;

    /**
     * Redis key前缀
     */
    private static final String SMS_CODE_PREFIX = "sms:code:";

    /**
     * 验证码过期时间（分钟）
     */
    private static final int CODE_EXPIRE_MINUTES = 5;

    /**
     * 发送频率限制（秒）
     */
    private static final int SEND_INTERVAL_SECONDS = 60;

    public SmsService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 发送验证码
     *
     * @param phone 手机号
     */
    public void sendVerifyCode(String phone) {
        log.info("发送验证码到手机号：{}", phone);

        // 检查发送频率
        String intervalKey = SMS_CODE_PREFIX + "interval:" + phone;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(intervalKey))) {
            throw new BusinessException("发送验证码过于频繁，请稍后再试");
        }

        // 生成6位随机验证码
        String code = generateCode();
        log.info("生成验证码：{}", code);

        try {
            // 创建阿里云短信客户端
            Client client = createClient();

            // 构建请求
            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(phone)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam("{\"code\":\"" + code + "\"}");

            // 发送短信
            SendSmsResponse response = client.sendSms(request);
            log.info("短信发送结果：Code={}, Message={}", response.getBody().getCode(), response.getBody().getMessage());

            if (!"OK".equals(response.getBody().getCode())) {
                throw new BusinessException("验证码发送失败：" + response.getBody().getMessage());
            }

            // 将验证码存储到Redis，5分钟过期
            String codeKey = SMS_CODE_PREFIX + phone;
            redisTemplate.opsForValue().set(codeKey, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);

            // 设置发送频率限制，60秒过期
            redisTemplate.opsForValue().set(intervalKey, "1", SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);

            log.info("验证码发送成功并存储到Redis");

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("发送验证码异常：", e);
            throw new BusinessException("验证码发送失败，请稍后重试");
        }
    }

    /**
     * 验证验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return true-验证成功，false-验证失败
     */
    public boolean verifyCode(String phone, String code) {
        log.info("验证验证码，手机号：{}，验证码：{}", phone, code);

        if (!StringUtils.hasText(code)) {
            throw new BusinessException("验证码不能为空");
        }

        String codeKey = SMS_CODE_PREFIX + phone;
        String storedCode = redisTemplate.opsForValue().get(codeKey);

        if (!StringUtils.hasText(storedCode)) {
            throw new BusinessException("验证码已过期或不存在");
        }

        if (!code.equals(storedCode)) {
            throw new BusinessException("验证码错误");
        }

        // 验证成功后删除验证码
        redisTemplate.delete(codeKey);
        log.info("验证码验证成功");
        return true;
    }

    /**
     * 生成6位随机验证码
     */
    private String generateCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    /**
     * 创建阿里云短信客户端
     */
    private Client createClient() throws Exception {
        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setEndpoint("dysmsapi.aliyuncs.com");
        return new Client(config);
    }
}

