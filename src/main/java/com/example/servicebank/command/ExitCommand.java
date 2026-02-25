package com.example.servicebank.command;

import org.springframework.stereotype.Component;

import java.util.Scanner;


@Component
public class ExitCommand implements OperationCommand{


    private final Scanner scanner ;

    public ExitCommand(Scanner scanner) {

        this.scanner = scanner;
    }


    @Override
    public void execute() {

        System.out.println("\nВыход из системы...");
        scanner.close();
        System.exit(0);


    }

    @Override
    public ConsoleOperationType getOperationType()
    {
        return ConsoleOperationType.EXIT;
    }
}
