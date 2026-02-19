package com.example.servicebank;

import com.example.servicebank.console.ConsoleListener;
import com.example.servicebank.service.AccountService;
import com.example.servicebank.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ServiceBankApplication {

    public static void main(String[] args) {

        SpringApplication.run(ServiceBankApplication.class, args);

    }

}
