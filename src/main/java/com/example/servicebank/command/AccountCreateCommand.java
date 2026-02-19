package com.example.servicebank.command;

import com.example.servicebank.model.Account;
import com.example.servicebank.model.User;
import com.example.servicebank.service.AccountService;
import com.example.servicebank.service.UserService;
import org.springframework.stereotype.Component;

import java.util.Scanner;


@Component
public class AccountCreateCommand implements OperationCommand{

    private final UserService userService;
    private final AccountService accountService;

    private final Scanner scanner = new Scanner(System.in);

    public AccountCreateCommand(UserService userService, AccountService accountService) {
        this.userService = userService;
        this.accountService = accountService;
    }


    @Override
    public void execute() {

        try{

            System.out.println("Введите ID пользователя:");
            int userId = Integer.parseInt(scanner.nextLine());

            boolean flag = false;
            for (User user : userService.showAllUsers()) {
                if (user.getId() == userId) {
                    user.getAccountList().add(accountService.createAccount(userId));
                    System.out.println("Счет успешно создан! ID счета: ");
                    flag = true;
                    break;
                }

            }if(!flag){
                System.out.println("Пользователя с таким ID не существует!");

            }
        }catch (NumberFormatException e){
            System.out.println("Не верный формат ввода " + e.getMessage());
        }catch (IllegalArgumentException e ){
            System.out.println("Ошибка " + e.getMessage());
        }

    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_CREATE;
    }
}
