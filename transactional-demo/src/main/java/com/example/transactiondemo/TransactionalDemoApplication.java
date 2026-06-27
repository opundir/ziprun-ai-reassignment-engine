package com.example.transactiondemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class TransactionalDemoApplication {

    public static void main(String[] args) {

        SpringApplication.run(TransactionalDemoApplication.class, args);
        System.out.println("Running");
    }
}
