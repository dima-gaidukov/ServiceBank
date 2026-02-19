package com.example.servicebank.command;

import com.example.servicebank.model.Account;
import com.example.servicebank.service.AccountService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Scanner;


@Component
public class AccountWithdrawCommand implements OperationCommand{

    private final Scanner scanner = new Scanner(System.in);
    private final AccountService accountService;

    public AccountWithdrawCommand(AccountService accountService) {
        this.accountService = accountService;
    }


    @Override
    public void execute() {

        try{

            System.out.println("Запрашиваем ID счета");

            int accountId = Integer.parseInt(scanner.nextLine());

            System.out.println("Введите сумму для снятия средств ");

            BigDecimal amount = new BigDecimal(scanner.nextLine().replace(',','.'));

            Account updateAccount = accountService.withdraw(accountId,amount);

            System.out.println("Успешно! Новый баланс: " + updateAccount.getAmountMoney());

        }catch (NumberFormatException e){
            System.out.println("Ошибка: неверный формат числа");
        }catch (IllegalArgumentException | IllegalStateException e ){
            System.out.println("Ошибка: " + e.getMessage());
        }

    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_WITHDRAW;
    }
}
