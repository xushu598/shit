package com.chuzhou.ich.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / OpenAPI 文档配置
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("滁州非遗数字导览与徽章系统 API")
                .description("非遗项目、传承人、地域、分类、图谱关系、知识测试、主题路线和数字徽章等接口")
                .version("1.0.0"));
    }
}
