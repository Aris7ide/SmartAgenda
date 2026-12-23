package com.example.agenda.infrastructure.sql.config;

import com.example.agenda.common.exception.DatabaseException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfigFactory {
    public DatabaseConfig createConfigFromProperties(String filePath, String databaseType) {
        Properties properties = loadProperties(filePath);
        String prefix = databaseType + ".db.";
        return new DatabaseConfig(
                properties.getProperty(prefix + "user"),
                properties.getProperty(prefix + "password"),
                properties.getProperty(prefix + "url"),
                properties.getProperty(prefix + "useSSL"));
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
