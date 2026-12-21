package com.chuzhou.ich.config;

import com.chuzhou.ich.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动时初始化管理员账号
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserService userService;

    @Override
    public void run(String... args) {
        try {
            userService.initAdmin();
            log.info("管理员账号初始化完成: admin / admin123");
        } catch (Exception e) {
            log.error("管理员账号初始化失败: {}", e.toString(), e);
        }
    }
}
