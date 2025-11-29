package com.cwsynth.carwrapsynthboot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j 接口文档配置（管理后台）
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI车衣换色系统 - 管理后台 API")
                        .version("1.0.0")
                        .description("AI车衣换色系统管理后台接口文档，包含颜色管理、贴图位置管理等功能")
                        .contact(new Contact()
                                .name("开发团队")
                                .email("dev@cwsynth.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}

