package com.example.servicebank.service;

import com.example.servicebank.config.AccountProperties;
import com.example.servicebank.config.TransactionHelper;
import com.example.servicebank.model.Account;
import com.example.servicebank.model.User;
import org.postgresql.core.NativeQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.management.Query;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Component
public class UserService {

    private final TransactionHelper transactionHelper;

    private final AccountService accountService;

    @Autowired
    public UserService(TransactionHelper transactionHelper, AccountService accountService) {
        this.transactionHelper = transactionHelper;
        this.accountService = accountService;
    }

    public User createUser(String login) {

        return transactionHelper.executeTransaction(session -> {
            String hql = "FROM User WHERE login = :login";
            List<User> existingUsers = session.createQuery(hql, User.class)
                    .setParameter("login", login)
                    .getResultList();
            if(!existingUsers.isEmpty()){
                throw new UserAlreadyExistsException("Пользователь " + login + " Уже существует");
            }

            User user = new User(login);
            session.persist(user);

            Account account = accountService.createAccountWithSession(user,session);
            user.addAccount(account);
            return user;

        });

    }


    public  List<User> showAllUsers() {

        return transactionHelper.executeTransaction(session -> {
            String hql = "FROM User";
            return session.createQuery(hql, User.class)
                    .getResultList();
        });
    }



                                    //спец искл для обработки
    public static class UserAlreadyExistsException extends RuntimeException{
        public UserAlreadyExistsException(String message) {
            super(message);
        }
    }

}
