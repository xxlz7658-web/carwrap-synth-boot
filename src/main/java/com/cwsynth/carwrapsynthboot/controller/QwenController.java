package com.cwsynth.carwrapsynthboot.controller;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesis;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisParam;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

/**
 * 通义千问AI接口控制器
 * 提供车衣改色文案生成和海报图片生成功能
 */
@RestController
@RequestMapping("/api/qwen")
public class QwenController {

    /** 阿里云百炼API Key，从配置文件注入 */
    @Value("${aliyun.bailian.api-key}")
    private String apiKey;

    /**
     * 生成车衣改色文案
     * 
     * @param color 车衣颜色
     * @return 生成的文案内容
     */
    @PostMapping("/wrap-desc")
    public String wrapDescription(@RequestParam String color) {
        try {
            Generation gen = new Generation();
            
            // 构建对话消息
            Message systemMsg = Message.builder()
                    .role(Role.SYSTEM.getValue())
                    .content("你是汽车改色文案专家，用30字以内介绍改色效果。")
                    .build();
            
            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
                    .content(String.format("帮我想一段%s改色车衣的文案", color))
                    .build();
            
            // 构建生成参数
            GenerationParam param = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model("qwen-plus")
                    .messages(Arrays.asList(systemMsg, userMsg))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .build();
            
            // 调用生成接口
            GenerationResult result = gen.call(param);
            
            // 提取生成的内容
            return result.getOutput().getChoices().get(0).getMessage().getContent();

        } catch (Exception e) {
            throw new RuntimeException("调用通义千问API失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成车衣改色海报图片
     * 
     * @param color 车衣颜色
     * @param carModel 车型
     * @return 包含图片URL的Map
     */
    @PostMapping("/wrap-poster")
    public Map<String, String> wrapPoster(@RequestParam String color,
                                          @RequestParam String carModel) {
        try {
            ImageSynthesis imageSynthesis = new ImageSynthesis();
            
            // 构建图片生成参数
            ImageSynthesisParam param = ImageSynthesisParam.builder()
                    .apiKey(apiKey)
                    .model("wanx-v1")
                    .prompt(String.format("%s哑光车衣，%s，侧光，4K，高清", color, carModel))
                    .size("1024*1024")
                    .n(1)
                    .build();
            
            // 调用图片生成接口
            ImageSynthesisResult result = imageSynthesis.call(param);

            // 提取图片URL（有效期24小时）
            String imageUrl = result.getOutput().getResults().get(0).get("url");

            return Map.of("imageUrl", imageUrl);

        } catch (Exception e) {
            throw new RuntimeException("调用通义万相API失败: " + e.getMessage(), e);
        }
    }
}

