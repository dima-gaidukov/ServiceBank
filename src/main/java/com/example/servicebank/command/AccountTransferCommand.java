package com.example.servicebank.command;

import com.example.servicebank.service.AccountService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Scanner;


@Component
public class AccountTransferCommand implements OperationCommand{

    private final AccountService accountService;
    private final Scanner scanner = new Scanner(System.in);

    public AccountTransferCommand(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void execute() {

        try {

            System.out.println("Введите ID счёта отправителя");
            int accFrom = Integer.parseInt(scanner.nextLine());
            System.out.println("Введите ID счёта получателя");
            int accTo = Integer.parseInt(scanner.nextLine());
            System.out.println("Введите сумму перевода");
            BigDecimal amountMoney = new BigDecimal(scanner.nextLine());

            accountService.transferMoney(accFrom,accTo,amountMoney);

        }catch (NumberFormatException e){
            System.out.println("Ошибка: неверный формат числа");
        }catch (IllegalArgumentException | IllegalStateException e ){
            System.out.println("Ошибка: " + e.getMessage());
        }


    }

    @Override
    public ConsoleOperationType getOperationType() {

        return ConsoleOperationType.ACCOUNT_TRANSFER;
    }
}
