package com.airesearch.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Central JDBC connection factory. Credentials are read from env first, then an ignored local properties file. */
public final class Database {
    private static final Properties CONFIG = load();
    private Database() { }
    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = Database.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) p.load(in);
        } catch (Exception e) { throw new ExceptionInInitializerError(e); }
        return p;
    }
    private static String setting(String env, String key, String fallback) {
        String value = System.getenv(env);
        if (value == null || value.isBlank()) value = CONFIG.getProperty(key, fallback);
        return value;
    }
    public static Connection getConnection() throws SQLException {
        String url = setting("DB_URL", "db.url", "");
        String user = setting("DB_USER", "db.username", "");
        String pass = setting("DB_PASSWORD", "db.password", "");
        if (url.isBlank() || user.isBlank() || pass.isBlank() || pass.equals("REPLACE_WITH_A_SECRET"))
            throw new SQLException("Database is not configured. Set DB_URL, DB_USER and DB_PASSWORD.");
        try {
            // Explicit loading is required in some servlet containers because the JDBC driver
            // is packaged in the web application's classloader rather than Tomcat's common loader.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver is missing from the application.", e);
        }
        return DriverManager.getConnection(url, user, pass);
    }
}
