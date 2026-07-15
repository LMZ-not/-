package com.library;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LibraryApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  图书管理借阅系统启动成功！");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("  管理员账号: admin / admin123");
        System.out.println("  普通用户: user / user123");
        System.out.println("========================================\n");
    }
}
