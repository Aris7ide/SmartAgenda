
package com.example.agenda.infrastructure.sql.dao.task;

import com.example.agenda.common.exception.DatabaseException;
import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.Status;
import com.example.agenda.common.persistence.DatabaseConnection;
import com.example.agenda.task.model.Task;
import com.example.agenda.task.repository.TaskDao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskDaoJDBC implements TaskDao {

    private final Connection connection;

    public TaskDaoJDBC(DatabaseConnection connection) {
        this.connection = connection.getConnection();
    }

    @Override
    public Task save(Task entity) {
        String sql = """
                INSERT INTO tasks
                (priority, status, text_title, text_content, date_proximity)
                VALUES (?, ?, ?, ?, ?)
                """;

        try {
            try (PreparedStatement statement = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                statement.setInt(1, entity.getPriority().ordinal());
                statement.setInt(2, entity.getStatus().ordinal());
                statement.setString(3, entity.getTitle());
                statement.setString(4, entity.getDescription());

                setDueDate(statement, entity.getDueDate());

                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new DatabaseException(
                                "Failed to retrieve generated task ID");
                    }

                    entity.setId(keys.getInt(1));
                }
            }

            queryDatabaseGeneratedCreationDate(entity);

            return entity;

        } catch (SQLException e) {
            throw new DatabaseException("Error saving task " + e.getMessage());
        }
    }

    private void queryDatabaseGeneratedCreationDate(Task entity) throws SQLException {
        String selectSql = """
                SELECT date_creation
                FROM tasks
                WHERE id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(selectSql)) {

            statement.setInt(1, entity.getId());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    entity.setCreatedOn(
                            resultSet.getTimestamp("date_creation")
                                    .toLocalDateTime());
                }
            }
        }
    }

    @Override
    public Task update(Task entity) {
        String sql = """
                UPDATE tasks
                SET priority = ?,
                    status = ?,
                    text_title = ?,
                    text_content = ?,
                    date_proximity = ?
                WHERE id = ?
                """;

        try {
            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, entity.getPriority().ordinal());
                statement.setInt(2, entity.getStatus().ordinal());
                statement.setString(3, entity.getTitle());
                statement.setString(4, entity.getDescription());

                setDueDate(statement, entity.getDueDate());

                statement.setInt(6, entity.getId());

                int affectedRows = statement.executeUpdate();

                if (affectedRows == 0) {

                    if (findById(entity.getId()).isEmpty()) {
                        throw new SQLException(
                                "Task not found: " + entity.getId());
                    }
                }
            }

            return entity;

        } catch (SQLException e) {
            throw new DatabaseException("Error updating task " + e.getMessage());
        }
    }

    @Override
    public void delete(Task entity) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try {
            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, entity.getId());
                statement.executeUpdate();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Error deleting task " + e.getMessage());
        }
    }

    @Override
    public Optional<Task> findById(Integer id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";

        try {
            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, id);

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        return mapResultSet(resultSet);
                    }
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Error finding task " + e.getMessage());
        }

        return Optional.empty();
    }

    @Override
    public List<Task> findAll() {
        String sql = "SELECT * FROM tasks";

        List<Task> tasks = new ArrayList<>();

        try {
            try (PreparedStatement statement =
                         connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    tasks.add(mapResultSet(resultSet).orElse(null));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Error finding all tasks " + e.getMessage());
        }

        return tasks;
    }

    @Override
    public void deleteAll() {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM tasks");
        } catch (SQLException e) {
            throw new DatabaseException("Error resetting tasks table: " + e.getMessage());
        }
    }

    private void setDueDate(PreparedStatement statement, Optional<LocalDateTime> dueDate) throws SQLException {
        if (dueDate != null && dueDate.isPresent()) {
            statement.setTimestamp(5, Timestamp.valueOf(dueDate.get()));
        } else {
            statement.setNull(5, Types.TIMESTAMP);
        }
    }

    private Optional<Task> mapResultSet(ResultSet resultSet) throws SQLException {
        return Optional.of(new Task(
                resultSet.getInt("id"),
                resultSet.getString("text_title"),
                resultSet.getString("text_content"),
                Priority.values()[resultSet.getInt("priority")],
                Optional.ofNullable(resultSet.getTimestamp("date_proximity")).map(Timestamp::toLocalDateTime),
                resultSet.getTimestamp("date_creation").toLocalDateTime(),
                Status.values()[resultSet.getInt("status")]
        ));
    }
}
