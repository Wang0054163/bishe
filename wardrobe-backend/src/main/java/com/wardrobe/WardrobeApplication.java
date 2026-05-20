package com.wardrobe;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智能衣柜管理系统 - 启动类
 *
 * @author Wardrobe Team
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.wardrobe.mapper")
public class WardrobeApplication {

    public static void main(String[] args) {
        SpringApplication.run(WardrobeApplication.class, args);
        System.out.println("====================================");
        System.out.println("  智能衣柜管理系统启动成功！");
        System.out.println("  接口地址：http://localhost:8081/api");
        System.out.println("====================================");
    }
}
