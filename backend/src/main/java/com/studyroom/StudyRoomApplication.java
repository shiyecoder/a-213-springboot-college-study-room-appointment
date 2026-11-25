package com.studyroom;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 高校自习室预约管理系统 - 启动类
 * 负责启动Spring Boot应用程序
 */
@SpringBootApplication
@MapperScan("com.studyroom.mapper")
public class StudyRoomApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudyRoomApplication.class, args);
    }
}
