package com.nexgile.factoryiq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FactoryIqApplication {
    public static void main(String[] args) {
        SpringApplication.run(FactoryIqApplication.class, args);
    }
}
