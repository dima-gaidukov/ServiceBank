package com.example.servicebank.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;


@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "amountMoney")
    private BigDecimal amountMoney;

    
    private boolean closed = false;

    public boolean isClosed() {
        return closed;
    }

    public Account() {
    }

    public Account(User user, BigDecimal amountMoney) {
        this.user = user;
        this.amountMoney = amountMoney;
        this.closed = false;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    public int getId() {
        return id;
    }


    public BigDecimal getAmountMoney() {
        return amountMoney;
    }

    public void setAmountMoney(BigDecimal amountMoney) {
        this.amountMoney = amountMoney;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return id == account.id && closed == account.closed && Objects.equals(user, account.user) && Objects.equals(amountMoney, account.amountMoney);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, user, amountMoney, closed);
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", user=" + user +
                ", amountMoney=" + amountMoney +
                ", closed=" + closed +
                '}';
    }
}
