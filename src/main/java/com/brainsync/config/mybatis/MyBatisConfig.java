package com.brainsync.config.mybatis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan(basePackages = "com.brainsync.domain.**.mapper")
public class MyBatisConfig {
}

