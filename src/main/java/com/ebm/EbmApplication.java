package com.ebm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 企业级权限管理后台 - 启动类
 */
@SpringBootApplication
@EnableAsync
@MapperScan("com.ebm.mapper")
public class EbmApplication {

    public static void main(String[] args) {
        SpringApplication.run(EbmApplication.class, args);
        System.out.println("=================================");
        System.out.println("  EBM 权限管理后台启动成功!");
        System.out.println("  API文档: http://localhost:8080/doc.html");
        System.out.println("=================================");
    }
}
