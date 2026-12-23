package com.example.agenda.common.persistence;

import com.example.agenda.common.exception.DatabaseException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfigFactory {
    public DatabaseConfig createConfigFromProperties(String filePath, String databaseType) {
        try (InputStream input = new FileInputStream(filePath)) {
            return createConfig(input, databaseType);
        } catch (IOException e) {
            throw new DatabaseException(e.getMessage());
        }
    }

    public DatabaseConfig createConfigFromResource(String resourceName, String databaseType) {
        try (InputStream input = getClass().getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new DatabaseException("Configuration resource not found: " + resourceName);
            }
            return createConfig(input, databaseType);
        } catch (IOException e) {
            throw new DatabaseException(e.getMessage());
        }
    }

    private DatabaseConfig createConfig(InputStream input, String databaseType) throws IOException {
        Properties properties = new Properties();
        properties.load(input);
        String prefix = databaseType + ".db.";
        return new DatabaseConfig(
                properties.getProperty(prefix + "user"),
                properties.getProperty(prefix + "password"),
                properties.getProperty(prefix + "url"),
                properties.getProperty(prefix + "useSSL"));
    }

}
