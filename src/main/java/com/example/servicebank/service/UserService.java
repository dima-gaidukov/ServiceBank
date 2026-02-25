package com.example.servicebank.service;

import com.example.servicebank.model.Account;
import com.example.servicebank.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Component
public class UserService {


    private final Map<Integer, User> usersMap;

    private int idCounter = 1;

    private final AccountService accountService;

    @Autowired
    public UserService(@Qualifier("userStorage") Map<Integer, User> userStorage, AccountService accountService) {
        this.usersMap = userStorage;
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
