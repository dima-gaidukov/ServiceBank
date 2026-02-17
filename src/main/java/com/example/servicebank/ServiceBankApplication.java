package com.example.servicebank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ServiceBankApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceBankApplication.class, args);
        System.out.println("Service Bank Application has been started");
    }

}
