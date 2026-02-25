package com.example.servicebank.command;

import com.example.servicebank.model.Account;
import com.example.servicebank.model.User;
import com.example.servicebank.service.UserService;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Scanner;

@Component
public class CreateUserCommand implements OperationCommand {

    private final UserService userService;

    private final Scanner scanner;

    public CreateUserCommand(UserService userService, Scanner scanner) {

        this.userService = userService;
        this.scanner = scanner;
    }


    @Override
    public void execute() {



        try{

            System.out.println("Введите имя пользователя");
            String login = scanner.nextLine();

            User user = userService.createUser(login);
            System.out.println("Пользователь добавлен");
            System.out.println("ID " + user.getId());
            System.out.println("Логин " + user.getLogin());
            System.out.println("Прикрепленный счет ");
            List<Account>accountList = user.getAccountList();
            if(!accountList.isEmpty()){
                Account account = accountList.get(0);
                System.out.println("ID счета " + account.getId());
                System.out.println("Баланс счета " + account.getAmountMoney());
            }
        }catch (Exception e){
            System.out.println("Ошибка при создание пользователя " + e.getMessage());
        }

    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.USER_CREATE;
    }
}
