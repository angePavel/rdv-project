package com.example.rdv;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class RdvProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(RdvProjectApplication.class, args);
    }
}
