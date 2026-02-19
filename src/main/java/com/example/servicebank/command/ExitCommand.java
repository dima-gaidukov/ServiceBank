package com.example.servicebank.command;

import java.util.Scanner;

public class ExitCommand implements OperationCommand{
    @Override
    public void execute() {

    }

    @Override
    public ConsoleOperationType getOperationType()
    {
        return ConsoleOperationType.EXIT;
    }
}
