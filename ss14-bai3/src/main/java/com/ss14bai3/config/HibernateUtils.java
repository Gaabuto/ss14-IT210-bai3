package com.ss14bai3.config;

import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Configuration;

public class HibernateUtils {
    private static final SessionFactory factory;

    static {
        factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .buildSessionFactory();
    }

    public static SessionFactory getSessionFactory() {
        return factory;
    }
}
