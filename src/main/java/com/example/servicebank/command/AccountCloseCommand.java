package com.example.servicebank.command;

import com.example.servicebank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class AccountCloseCommand implements OperationCommand{

    private final AccountService accountService;
    private final Scanner scanner ;

    @Autowired
    public AccountCloseCommand(AccountService accountService, Scanner scanner) {
        this.accountService = accountService;
        this.scanner = scanner;

    }


    @Override
    public void execute() {

        try {
            System.out.println("Введите ID счета");
            int accountId = Integer.parseInt(scanner.nextLine());
            accountService.closeAccount(accountId);

        }catch (NumberFormatException e){
            System.out.println("Ошибка: неверный формат числа");
        }catch (Exception e ){
            System.out.println("Ошибка: " + e.getMessage());
        }




    }

    @Override
    public ConsoleOperationType getOperationType() {

        return ConsoleOperationType.ACCOUNT_CLOSE;
    }
}
