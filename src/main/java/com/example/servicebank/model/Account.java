package com.example.servicebank.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Account {

    private final int id;

    private final int userId;

    private BigDecimal amountMoney;

    private boolean closed = false;

    public boolean isClosed() {
        return closed;
    }

    public Account(int id, int userId, BigDecimal amountMoney) {
        this.id = id;
        this.userId = userId;
        this.amountMoney = amountMoney;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public BigDecimal getAmountMoney() {
        return amountMoney;
    }

    public void setAmountMoney(BigDecimal amountMoney) {
        this.amountMoney = amountMoney;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return id == account.id && userId == account.userId && amountMoney == account.amountMoney;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, amountMoney);
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", userId=" + userId +
                ", amountMoney=" + amountMoney +
                '}';
    }
}
