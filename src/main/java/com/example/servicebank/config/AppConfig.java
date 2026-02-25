package com.example.servicebank.config;

import com.example.servicebank.model.Account;
import com.example.servicebank.model.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

@Configuration
@ComponentScan("com.example.servicebank")
@PropertySource("classpath:application.properties")
public class AppConfig {

    @Bean(name = "userStorage")
    public Map<Integer, User> userStorage(){

        return new HashMap<>();
    }

    @Bean(name = "accountStorage")
    public Map<Integer, Account> accountStorage(){

        return new HashMap<>();
    }

    @Bean
    public Scanner scanner(){
        return new Scanner(System.in);
    }


}
