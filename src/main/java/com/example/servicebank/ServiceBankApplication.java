package com.example.servicebank;

import com.example.servicebank.config.AppConfig;
import com.example.servicebank.console.ConsoleListener;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;


public class ServiceBankApplication {

    public static void main(String[] args) {

        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);


        ConsoleListener consoleListener = context.getBean(ConsoleListener.class);
        consoleListener.start();



    }

}
