package com.example.servicebank.service;

import com.example.servicebank.config.AccountProperties;
import com.example.servicebank.config.TransactionHelper;
import com.example.servicebank.model.Account;
import com.example.servicebank.model.User;
import jakarta.persistence.Query;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.security.auth.login.AccountNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class AccountService {

    private final AccountProperties accountProperties;
    private final TransactionHelper transactionHelper;


    @Autowired
    public AccountService(AccountProperties accountProperties,TransactionHelper transactionHelper) {
        this.accountProperties = accountProperties;
        this.transactionHelper = transactionHelper;
    }

        //при создание юзера
    public Account createAccountWithSession(User user,Session session) {
        Account account = new Account(user,accountProperties.getDefaultAmount());
        session.persist(account);
        return  account;
    }


            //Отдельный акк
    public Account createAccount(User user) {

        return transactionHelper.executeTransaction(session -> {
            Account account = new Account(user,accountProperties.getDefaultAmount());
            session.persist(account);
            return account;
        });

    }

    public Optional<Account> findAccountById(int id ) {

        return transactionHelper.executeTransaction(session -> {

            Account account = session.get(Account.class,id);
            return Optional.ofNullable(account);

        });
    }

    public Account deposit(int accountId, BigDecimal amount) {

        if(amount == null){
            throw new IllegalArgumentException("Сумма не может быть null");
        }

        if(amount.compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной");
        }

        return transactionHelper.executeTransaction(session -> {
            Account account = session.get(Account.class,accountId);

            if(account==null){
                throw new IllegalArgumentException("Счёт с ID " + accountId + " не найден");
            }

            BigDecimal currentBalance = account.getAmountMoney();
            if(currentBalance == null){
                currentBalance = BigDecimal.ZERO;
                account.setAmountMoney(currentBalance);
            }

            BigDecimal newBalance = currentBalance.add(amount);
            account.setAmountMoney(newBalance);
            System.out.println("Счёт ID: " + accountId + ", Пользователь: "
                    + account.getUser().getId() + ", Пополнение: "
                    + account.getAmountMoney() + ", Новый баланс: " + newBalance);
            return  account;

        });

    }

    public Account withdraw(int accountId, BigDecimal amount){

        if(amount == null){
            throw new IllegalArgumentException("Сумма не может быть null");
        }

        if(amount.compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Сумма снятия должны быть положительной");
        }
        return transactionHelper.executeTransaction(session -> {

            Query query = session.createQuery(
                    "UPDATE Account a " +
                            "SET a.amountMoney = a.amountMoney - :amount " +
                            "WHERE a.id = :id " +
                            "AND a.amountMoney >= :amount"
            );
            query.setParameter("amount",amount);
            query.setParameter("id",accountId);

            int updateRows = query.executeUpdate();
            if(updateRows == 0){
                Account account = session.get(Account.class,accountId);

                if(account==null){
                    throw new IllegalArgumentException("Счёт с ID " + accountId + " не найден");
                }
                BigDecimal currentBalance = account.getAmountMoney() != null
                        ?account.getAmountMoney()
                        : BigDecimal.ZERO;

                if(currentBalance.compareTo(amount)<0){
                    throw new IllegalArgumentException("Недостаточно средств на счёте. Текущий баланс: " + currentBalance);
                }

                throw new RuntimeException("Не удалось выполнить операцию снятия");

            }

            Account updateAccount = session.get(Account.class,accountId);
            System.out.println("Счёт " + accountId + " снято " + amount +
                    ". Новый баланс: " + updateAccount.getAmountMoney());

            return updateAccount;
        });
    }

    public void transferMoney(int fromAccount, int toAccount, BigDecimal amount){

        if(amount == null){
            throw new IllegalArgumentException("Сумма не может быть null");
        }

        if(amount.compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Сумма снятия должны быть положительной");
        }

        if (fromAccount == toAccount) {
            throw new IllegalArgumentException("Нельзя перевести средства на тот же счёт отправителя.");
        }

        transactionHelper.executeTransaction(session -> {

            Account from = session.get(Account.class,fromAccount, LockMode.PESSIMISTIC_WRITE);
            Account to = session.get(Account.class,toAccount, LockMode.PESSIMISTIC_WRITE);

            if (from == null) {
                throw new IllegalArgumentException("Счёт-отправитель с ID " + fromAccount + " не найден");
            }
            if (to == null) {
                throw new IllegalArgumentException("Счёт-получатель с ID " + toAccount + " не найден");
            }

            if (from.isClosed()) {
                throw new IllegalStateException("Счёт-отправитель закрыт");
            }
            if (to.isClosed()) {
                throw new IllegalStateException("Счёт-получатель закрыт");
            }

            BigDecimal fromBalance = from.getAmountMoney() != null
                    ? from.getAmountMoney()
                    : BigDecimal.ZERO;

            if(fromBalance.compareTo(amount) < 0){
                throw new IllegalArgumentException("Недостаточно средств на счёте-отправителе");
            }

            double commission = accountProperties.getTransferCommission();

            BigDecimal amountReceived = amount;

            if(from.getUser().getId() != to.getUser().getId()){
                amountReceived = amount.subtract(BigDecimal.valueOf(commission));

                if(amountReceived.compareTo(BigDecimal.ZERO)<=0){
                    throw new IllegalArgumentException(
                            "Сумма перевода после комиссии должна быть положительной"
                    );
                }
            }

            Query debitQuery = session.createQuery(
                    "UPDATE Account a " +
                            "SET a.amountMoney = a.amountMoney - :amount " +
                            "WHERE a.id = :id " +
                            "AND a.amountMoney >= :amount"
            );
            debitQuery.setParameter("amount",amount);
            debitQuery.setParameter("id",fromAccount);

            int debitRows = debitQuery.executeUpdate();
            if(debitRows == 0){
                throw new RuntimeException("Не удалось списать средства");
            }

            Query creditQuery = session.createQuery(
                    "UPDATE Account a " +
                            "SET a.amountMoney = COALESCE(a.amountMoney, 0) + :amount " +
                            "WHERE a.id = :id"
            );
            creditQuery.setParameter("amount",amountReceived);
            creditQuery.setParameter("id",toAccount);

            int  creditRows = creditQuery.executeUpdate();
            if(creditRows == 0){
                throw new RuntimeException("Не удалось зачислить средства");
            }

            System.out.println("Перевод выполнен:");
            System.out.println("  Отправитель: счёт ID " + fromAccount +
                    " (пользователь ID " + from.getUser().getId() + ")" +
                    ", списано: " + amount);
            System.out.println("  Получатель: счёт ID " + toAccount +
                    " (пользователь ID " + to.getUser().getId() + ")" +
                    ", зачислено: " + amountReceived);
            if (from.getUser().getId() != to.getUser().getId()) {
                System.out.println("  Удержана комиссия: " + commission);
            }

        });

    }

    public void closeAccount(int accountId) {
        transactionHelper.executeTransaction(session -> {

            Account accountToClose = session.get(Account.class, accountId, LockMode.PESSIMISTIC_WRITE);

            if (accountToClose == null) {
                throw new IllegalArgumentException("Счёт с ID " + accountId + " не найден");
            }

            if (accountToClose.isClosed()) {
                throw new IllegalStateException("Счёт с ID " + accountId + " уже закрыт");
            }

            int userId = accountToClose.getUser().getId();

            Query openAccountsQuery = session.createQuery(
                    "FROM Account a WHERE a.user.id = :userId AND a.closed = false",
                    Account.class
            );
            openAccountsQuery.setParameter("userId", userId);
            List<Account> userOpenAccounts = openAccountsQuery.getResultList();

            if (userOpenAccounts.size() <= 1) {
                throw new IllegalStateException("Нельзя закрыть единственный открытый счёт пользователя");
            }

            Account targetAccount = userOpenAccounts.stream()
                    .filter(account -> account.getId() != accountId)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Не найден счёт для перевода средств"));

            BigDecimal balanceToTransfer = accountToClose.getAmountMoney() != null
                    ? accountToClose.getAmountMoney()
                    : BigDecimal.ZERO;

            if (balanceToTransfer.compareTo(BigDecimal.ZERO) > 0) {

                Query zeroBalanceQuery = session.createQuery(
                        "UPDATE Account a SET a.amountMoney = 0 WHERE a.id = :accountId"
                );
                zeroBalanceQuery.setParameter("accountId", accountId);
                zeroBalanceQuery.executeUpdate();

                Query transferQuery = session.createQuery(
                        "UPDATE Account a " +
                                "SET a.amountMoney = COALESCE(a.amountMoney, 0) + :amount " +
                                "WHERE a.id = :targetId"
                );
                transferQuery.setParameter("amount", balanceToTransfer);
                transferQuery.setParameter("targetId", targetAccount.getId());
                transferQuery.executeUpdate();

                System.out.println("Средства в размере " + balanceToTransfer +
                        " переведены со счёта " + accountId +
                        " на счёт " + targetAccount.getId());
            }

            Query closeQuery = session.createQuery(
                    "UPDATE Account a SET a.closed = true WHERE a.id = :accountId"
            );
            closeQuery.setParameter("accountId", accountId);
            closeQuery.executeUpdate();

            System.out.println("Счёт " + accountId + " успешно закрыт");

            return null;
        });
    }
}
