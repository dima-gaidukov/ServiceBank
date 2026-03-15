package com.example.servicebank.config;


import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;
import java.util.function.Function;

@Component
public class TransactionHelper {

    private final SessionFactory sessionFactory;

    public TransactionHelper(SessionFactory sessionFactory) {

        this.sessionFactory = sessionFactory;
    }

    public void executeTransaction(Consumer<Session> consumer) {

        Transaction transaction = null;

        try(Session session = sessionFactory.openSession()) {

            transaction = session.getTransaction();

            transaction.begin();

            consumer.accept(session);

            transaction.commit();

        }catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }

    }

    public <T> T executeTransaction(Function<Session, T> consumer) {

        Transaction transaction = null;

        try(Session session = sessionFactory.openSession()) {

            transaction = session.getTransaction();

            transaction.begin();

            var  result = consumer.apply(session);

            transaction.commit();

            return result;
        }catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }

    }
}
