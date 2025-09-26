package com.example.demo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 仓库管理系统启动类
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
@SpringBootApplication(exclude = {
    org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class,
    org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
    com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration.class
})
// 暂时注释掉MapperScan，因为我们排除了数据源
// @MapperScan("com.example.demo.mapper")
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
        System.out.println("===========================================");
        System.out.println("仓库管理系统启动成功！");
        System.out.println("后端服务地址: http://localhost:8080/api/");
        System.out.println("API文档地址: http://localhost:8080/swagger-ui.html");
        System.out.println("测试接口: http://localhost:8080/api/user/list");
        System.out.println("===========================================");
    }

}
