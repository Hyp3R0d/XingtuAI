package com.xingtuai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.xingtuai.mapper")
public class XingtuaiApplication {
    public static void main(String[] args) {
        SpringApplication.run(XingtuaiApplication.class, args);
    }
}