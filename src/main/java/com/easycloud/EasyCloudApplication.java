package com.easycloud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EasyCloudApplication {

    public static void main(String[] args) {
        SpringApplication.run(EasyCloudApplication.class, args);
    }

}
