package com.example.servicebank.service;

import com.example.servicebank.config.AccountProperties;
import com.example.servicebank.model.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.security.auth.login.AccountNotFoundException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class AccountService {

    private final AccountProperties accountProperties;

    private final Map<Integer, Account> accountsMap = new HashMap<>();

    private int accountCounter = 1;

    @Autowired
    public AccountService(AccountProperties accountProperties) {
        this.accountProperties = accountProperties;
    }


    public Account findAccountById(int accountId) {

        Account accId = accountsMap.get(accountId);
        if(accId == null){
            throw new IllegalArgumentException("Счёт с ID " + accountId + " не найден");

        }

        return accId;
    }

    public Account createAccount(int userId){

        int accountId = accountCounter++;
        Account account = new Account(accountId, userId,accountProperties.getDefaultAmount());
        accountsMap.put(accountId,account);
        return account;

    }

    public Account deposit(int accountId, BigDecimal amount) {

        if(amount.compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной");
        }

        Account account = accountsMap.get(accountId);

        if(account==null){
            throw new IllegalArgumentException("Счёт с ID " + accountId + " не найден");
        }

        BigDecimal newBalance = account.getAmountMoney().add(amount);
        account.setAmountMoney(newBalance);

        System.out.println("Счёт " + accountId + " пополнен на " + amount + ". Новый баланс: " + newBalance);

//        if (account.isClosed()) {
//            throw new IllegalStateException("Счёт закрыт");
//        }

        return account;



    }

    public Account withdraw(int accountId, BigDecimal amount){

        if(amount.compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Сумма снятия должны быть положительной");
        }

        Account account = accountsMap.get(accountId);

        if(account==null){
            throw new IllegalArgumentException("Счёт с ID " + accountId + " не найден");
        }

        BigDecimal currentBalance = account.getAmountMoney();

        if(currentBalance.compareTo(amount)<0){
            throw new IllegalArgumentException("Недостаточно средств на счёте. Текущий баланс: " + currentBalance);
        }

        BigDecimal newBalance = currentBalance.subtract(amount);

        account.setAmountMoney(newBalance);

        System.out.println("Счёт " + accountId + " пополнен на " + amount + ". Новый баланс: " + newBalance);

        return account;

    }

    public void transferMoney(int fromAccount, int toAccount, BigDecimal amount){

        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Сумма перевода должна быть положительной");
        }

        Account accFrom = findAccountById(fromAccount);

        Account accTo = findAccountById(toAccount);

        if (accFrom.getId() == accTo.getId()){
            throw new IllegalArgumentException("Нельзя перевести средства на тот же счёт отправителя.");
        }

        if(accFrom.isClosed() || accTo.isClosed()){
            throw new IllegalStateException("Счёт-отправитель закрыт");
        }

        if(accFrom.getAmountMoney().compareTo(amount) < 0){
            throw new IllegalArgumentException("Недостаточно средств на счёте-отправителе");
        }


        double commission = accountProperties.getTransferCommission();

        BigDecimal amountReceived = amount;

        if(accFrom.getUserId() != accTo.getUserId()){
            amountReceived = amount.subtract(BigDecimal.valueOf(commission));
        }

        BigDecimal newBalance = accFrom.getAmountMoney().subtract(amount);
        accFrom.setAmountMoney(newBalance);

        BigDecimal newToBalance = accTo.getAmountMoney().add(amountReceived);
        accTo.setAmountMoney(newToBalance);


        System.out.println("Перевод выполнен:");
        System.out.println("  Отправитель: счёт " + accFrom + ", списано: " + amount);
        System.out.println("  Получатель: счёт " + accTo + ", зачислено: " + amountReceived);



    }

    public void closeAccount(int accountId){

        Account accountToClose = accountsMap.get(accountId);

        if(accountToClose==null ){
            throw new IllegalArgumentException("Счёт с ID " + accountId + " не найден");
        }
        if(accountToClose.isClosed()){
            throw new IllegalStateException("Счёт с ID " + accountId + " уже закрыт");
        }

        int userId = accountToClose.getUserId();

        List<Account> userAccount = accountsMap.values().stream()
                .filter(account -> account.getUserId() == userId && !account.isClosed())
                .collect(Collectors.toList());

        if(userAccount.size() <=1  ){
            throw new IllegalStateException("Нельзя закрыть единственный счёт пользователя");

        }


        Account targetAccount = userAccount.stream()
                .filter(account -> account.getId() != accountId)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Не найден счёт для перевода средств"));

        BigDecimal balanceToTransfer = accountToClose.getAmountMoney();
        if(balanceToTransfer.compareTo(BigDecimal.ZERO) > 0){
            accountToClose.setAmountMoney(BigDecimal.ZERO);
            BigDecimal newTargetBalance = targetAccount.getAmountMoney().add(balanceToTransfer);
            targetAccount.setAmountMoney(newTargetBalance);

            System.out.println("Средства в размере " + balanceToTransfer +
                    " переведены со счёта " + accountId +
                    " на счёт " + targetAccount.getId());

        }

        accountToClose.setClosed(true);
        System.out.println("Счёт " + accountId + " успешно закрыт");

    }

}
