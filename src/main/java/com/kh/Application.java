package com.kh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 4.0.5 application entry point.
 * Replaces the old web.xml + applicationContext.xml + dispatcher-servlet.xml WAR deployment.
 * Run as an executable JAR: java -jar khadmin-1.0.jar
 */
@SpringBootApplication(scanBasePackages = {"com", "edumgt", "main"})
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
