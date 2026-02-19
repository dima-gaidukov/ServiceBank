package com.example.servicebank.command;

import com.example.servicebank.model.Account;
import com.example.servicebank.model.User;
import com.example.servicebank.service.UserService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class showAllUsersCommand implements OperationCommand{


    private  final UserService userService;
    public showAllUsersCommand(UserService userService) {
        this.userService = userService;
    }


    @Override
    public void execute() {
        try{
            List<User> users = userService.showAllUsers();

            System.out.println("\n=== СПИСОК ПОЛЬЗОВАТЕЛЕЙ ===");
            System.out.println("Всего пользователей: " + users.size());
            System.out.println("=".repeat(50));


            for(User user:users){
                System.out.println("👤 ID: " + user.getId() + " | Логин: " + user.getLogin());
                List<Account> accounts = user.getAccountList();
                if(accounts.isEmpty()){
                    System.out.println("   Нет счетов");
                }else{
                    for (Account account:accounts) {
                        System.out.println("   • Счёт #" + account.getId() +
                                " | Баланс: " + account.getAmountMoney());
                    }
                }
            }
        }catch (RuntimeException e){
            System.out.println("ℹ️ " + e.getMessage());
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return  ConsoleOperationType.SHOW_ALL_USERS;
    }
}
