package com.splitwise.database;

import com.splitwise.model.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;
import org.hibernate.service.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;

/**
 * Database manager for handling Hibernate configuration and session management
 */
public class DatabaseManager {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static DatabaseManager instance;
    private SessionFactory sessionFactory;
    
    private DatabaseManager() {}
    
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    public void initialize() {
        try {
            Configuration configuration = new Configuration();
            
            // Database connection properties
            Properties settings = new Properties();
            settings.put(Environment.DRIVER, "com.mysql.cj.jdbc.Driver");
            settings.put(Environment.URL, "jdbc:mysql://localhost:3306/splitwise?useSSL=false&serverTimezone=UTC");
            settings.put(Environment.USER, "root");
            settings.put(Environment.PASS, "password");
            settings.put(Environment.DIALECT, "org.hibernate.dialect.MySQL8Dialect");
            
            // Hibernate settings
            settings.put(Environment.SHOW_SQL, "true");
            settings.put(Environment.FORMAT_SQL, "true");
            settings.put(Environment.HBM2DDL_AUTO, "update");
            settings.put(Environment.CURRENT_SESSION_CONTEXT_CLASS, "thread");
            
            configuration.setProperties(settings);
            
            // Add entity classes
            configuration.addAnnotatedClass(User.class);
            configuration.addAnnotatedClass(Group.class);
            configuration.addAnnotatedClass(Expense.class);
            configuration.addAnnotatedClass(Balance.class);
            configuration.addAnnotatedClass(ExpenseParticipant.class);
            
            ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties())
                    .build();
            
            sessionFactory = configuration.buildSessionFactory(serviceRegistry);
            logger.info("Database connection established successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize database", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }
    
    public Session getSession() {
        if (sessionFactory == null) {
            throw new IllegalStateException("Database not initialized");
        }
        return sessionFactory.getCurrentSession();
    }
    
    public void close() {
        if (sessionFactory != null) {
            sessionFactory.close();
            logger.info("Database connection closed");
        }
    }
}
