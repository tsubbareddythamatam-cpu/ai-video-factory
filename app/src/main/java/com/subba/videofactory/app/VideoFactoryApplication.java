package com.subba.videofactory.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.subba.videofactory", "org.subbu"})
public class VideoFactoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(VideoFactoryApplication.class, args);
    }
}
