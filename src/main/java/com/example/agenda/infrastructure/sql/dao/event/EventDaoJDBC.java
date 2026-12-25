package com.example.agenda.infrastructure.sql.dao.event;

import com.example.agenda.common.exception.DatabaseException;
import com.example.agenda.common.exception.EntityNotFound;
import com.example.agenda.common.persistence.DatabaseConnection;
import com.example.agenda.event.model.Event;
import com.example.agenda.event.model.EventRepetition;
import com.example.agenda.event.repository.EventDao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class EventDaoJDBC implements EventDao {
    private final Connection connection;

    public EventDaoJDBC(DatabaseConnection connection) {
        this.connection = connection.getConnection();
    }

    @Override
    public Event save(Event entity) {
        String sql = """
                INSERT INTO events
                (repetition_type, repetition_date, text_title)
                VALUES (?, ?, ?)
                """;

        try {
            try (PreparedStatement statement = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                statement.setInt(1, entity.getRepetitionType().ordinal());
                setOptionalDate(statement, 2, entity.getRepetitionDate());
                statement.setString(3, entity.getTitle());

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

    @Override
    public Event update(Event entity) {
        String sql = """
                UPDATE events
                SET text_title = ?, repetition_date = ?, repetition_type = ?
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getTitle());
            setOptionalDate(statement, 2, entity.getRepetitionDate());
            statement.setInt(3, entity.getRepetitionType().ordinal());
            statement.setInt(4, entity.getId());

            if (statement.executeUpdate() == 0) {
                return findById(entity.getId()).orElseThrow(() ->
                        new EntityNotFound("No event found for ID " + entity.getId()));
            }
            return entity;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating event " + e.getMessage());
        }
    }

    @Override
    public void delete(Event event) {
        String sql = "DELETE FROM events WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, event.getId());
            if (statement.executeUpdate() == 0) {
                throw new NoSuchElementException("No event found for ID " + event.getId());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatabaseException("Cannot delete event because other records still reference it");
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting event " + e.getMessage());
        }
    }

    @Override
    public void deleteAll() {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM events");
        } catch (SQLException e) {
            throw new DatabaseException("Error resetting events table: " + e.getMessage());
        }
    }

    @Override
    public Optional<Event> findById(Integer id) {
        String sql = """
                SELECT id, repetition_type, repetition_date, text_title, date_creation
                FROM events
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapResultSet(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding event " + e.getMessage());
        }
    }

    @Override
    public List<Event> findAll() {
        String sql = """
                SELECT id, repetition_type, repetition_date, text_title, date_creation
                FROM events
                ORDER BY id
                """;
        List<Event> events = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                events.add(mapResultSet(resultSet));
            }
            return events;
        } catch (SQLException e) {
            throw new DatabaseException("Error listing events " + e.getMessage());
        }
    }

    private void queryDatabaseGeneratedCreationDate(Event entity) throws SQLException {
        String selectSql = """
                SELECT date_creation
                FROM events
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
    private void setOptionalDate(PreparedStatement statement, int index, Optional<LocalDate> date) throws SQLException {
        if (date != null && date.isPresent()) {
            statement.setDate(index, Date.valueOf(date.get()));
        } else {
            statement.setNull(index, Types.DATE);
        }
    }
    private Event mapResultSet(ResultSet resultSet) throws SQLException {
        return new Event(
                resultSet.getInt("id"),
                EventRepetition.values()[resultSet.getInt("repetition_type")],
                Optional.ofNullable(resultSet.getObject("repetition_date", LocalDate.class)),
                resultSet.getString("text_title"),
                resultSet.getTimestamp("date_creation").toLocalDateTime()
        );
    }
}
