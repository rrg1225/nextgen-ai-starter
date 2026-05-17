package com.nextgen.ai.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication(scanBasePackages = "com.nextgen.ai")
@ConfigurationPropertiesScan(basePackages = "com.nextgen.ai")
public class NextGenAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(NextGenAiApplication.class, args);
    }
}
