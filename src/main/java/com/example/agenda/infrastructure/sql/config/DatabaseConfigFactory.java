package com.example.agenda.infrastructure.sql.config;

import com.example.agenda.common.exception.DatabaseException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfigFactory {

    public DatabaseConfig createConfigFromProperties(String filePath) {
        Properties properties = loadProperties(filePath);
        return new DatabaseConfig(
                properties.getProperty("mysql.db.user"),
                properties.getProperty("mysql.db.password"),
                properties.getProperty("mysql.db.url"),
                properties.getProperty("mysql.db.useSSL"));
    }

    private Properties loadProperties(String filePath) {
        try (InputStream fs = new FileInputStream(filePath)) {
            Properties props = new Properties();
            props.load(fs);
            return props;
        } catch (IOException e) {
            throw new DatabaseException(e.getMessage());
        }
    }
}
