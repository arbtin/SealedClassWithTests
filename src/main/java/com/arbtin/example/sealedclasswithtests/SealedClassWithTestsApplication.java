package com.arbtin.example.sealedclasswithtests;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class SealedClassWithTestsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SealedClassWithTestsApplication.class, args);
    }

}
