package com.example.servicebank.service;

import com.example.servicebank.config.AccountProperties;
import com.example.servicebank.model.Account;
import com.example.servicebank.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class UserService {


    private final Map<Integer,User> usersMap =  new HashMap<>();

    private int idCounter = 1;

    private final AccountService accountService;


    @Autowired
    public UserService(AccountService accountService) {
        this.accountService = accountService;
    }


    public User createUser(String login) {

        for(User user : usersMap.values()){
            if(login.equals(user.getLogin())){
                throw new RuntimeException("Пользователь " + login + " Уже существует");
            }
        }

        int userId = idCounter++;
        User user = new User(userId,login);
        Account account = accountService.createAccount(userId);
        user.addAccount(account);
        usersMap.put(userId,user);
        return user;


    }


    public List<User> showAllUsers() {
        if(usersMap.isEmpty()){
            throw new RuntimeException("Пользователей еще нет!");
        }
        return new ArrayList<>(usersMap.values());

    }

}
