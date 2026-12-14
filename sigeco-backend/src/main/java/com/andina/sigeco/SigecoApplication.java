package com.andina.sigeco;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SigecoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SigecoApplication.class, args);
        System.out.println("========== SIGECO INICIADO ==========");
    }
}
