package com.multitim;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class MultiTimApplication {
    public static void main(String[] args) {
        SpringApplication.run(MultiTimApplication.class, args);
    }
}
