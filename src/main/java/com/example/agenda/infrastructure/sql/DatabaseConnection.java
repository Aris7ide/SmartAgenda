package com.example.agenda.infrastructure.sql;


import com.example.agenda.common.exception.DatabaseException;
import com.example.agenda.infrastructure.sql.config.DatabaseConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@RequiredArgsConstructor
@Getter
public class DatabaseConnection {

    private final DatabaseConfig config;
    private Connection connection;

    public Connection getConnection() throws DatabaseException {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(config.url(), config.username(), config.password());
            } catch (SQLException e) {
                throw new DatabaseException(e.getMessage());
            }
        }
        return connection;
    }

    public void closeConnection() throws DatabaseException {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                throw new DatabaseException(e.getMessage());
            }
        }
    }

}
