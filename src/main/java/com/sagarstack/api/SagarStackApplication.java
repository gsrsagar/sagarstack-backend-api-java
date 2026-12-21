package com.sagarstack.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableFeignClients
@EnableJpaRepositories(considerNestedRepositories = true)
public class SagarStackApplication {
    public static void main(String[] args) {
        SpringApplication.run(SagarStackApplication.class, args);
    }
}
