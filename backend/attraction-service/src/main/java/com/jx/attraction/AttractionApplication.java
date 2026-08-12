package com.jx.attraction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.jx")
@EnableFeignClients(basePackages = "com.jx.api.client")
public class AttractionApplication {
    public static void main(String[] args) {
        SpringApplication.run(AttractionApplication.class, args);
    }
}
