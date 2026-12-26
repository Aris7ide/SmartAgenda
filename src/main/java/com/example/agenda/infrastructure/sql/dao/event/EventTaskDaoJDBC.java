package com.example.agenda.infrastructure.sql.dao.event;

import com.example.agenda.common.exception.DatabaseException;
import com.example.agenda.common.persistence.DatabaseConnection;
import com.example.agenda.event.task.repository.EventTaskDao;
import com.example.agenda.infrastructure.sql.dao.task.TaskRowMapper;
import com.example.agenda.task.model.Task;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EventTaskDaoJDBC implements EventTaskDao {
    private final Connection connection;

    public EventTaskDaoJDBC(DatabaseConnection databaseConnection) {
        connection = databaseConnection.getConnection();
    }

    @Override
    public boolean addTask(int eventId, int taskId) {
        return updateLink("INSERT INTO event_tasks (events_id, tasks_id) VALUES (?, ?)", eventId, taskId);
    }

    @Override
    public boolean removeTask(int eventId, int taskId) {
        return updateLink("DELETE FROM event_tasks WHERE events_id = ? AND tasks_id = ?", eventId, taskId);
    }

    private boolean updateLink(String sql, int eventId, int taskId) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);
            statement.setInt(2, taskId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating event-task link: " + e.getMessage());
        }
    }

    @Override
    public List<Task> findTasksByEventId(int eventId) {
        String sql = """
                SELECT t.*
                FROM tasks t
                JOIN event_tasks et ON et.tasks_id = t.id
                WHERE et.events_id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);
            try (ResultSet rows = statement.executeQuery()) {
                List<Task> tasks = new ArrayList<>();
                while (rows.next()) {
                    tasks.add(TaskRowMapper.map(rows));
                }
                return tasks;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding tasks for event: " + e.getMessage());
        }
    }

    @Override
    public boolean exists(int eventId, int taskId) {
        String sql = "SELECT 1 FROM event_tasks WHERE events_id = ? AND tasks_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);
            statement.setInt(2, taskId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking event-task link: " + e.getMessage());
        }
    }
}
