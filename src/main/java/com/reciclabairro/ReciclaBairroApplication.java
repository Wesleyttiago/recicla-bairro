package com.reciclabairro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ReciclaBairroApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReciclaBairroApplication.class, args);
    }
}
