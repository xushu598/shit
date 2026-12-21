package com.chuzhou.ich;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 滁州非遗数字导览与徽章系统 - 后端启动类
 */
@SpringBootApplication
@MapperScan("com.chuzhou.ich.mapper")
public class IchApplication {

    public static void main(String[] args) {
        SpringApplication.run(IchApplication.class, args);
    }
}
