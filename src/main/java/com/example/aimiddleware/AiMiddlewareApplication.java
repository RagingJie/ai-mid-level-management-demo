package com.example.aimiddleware;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AiMiddlewareApplication {
    /** 启动 Spring Boot 服务并加载 REST 接口与配置组件。
     * @param args JVM 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(AiMiddlewareApplication.class, args);
    }
}
