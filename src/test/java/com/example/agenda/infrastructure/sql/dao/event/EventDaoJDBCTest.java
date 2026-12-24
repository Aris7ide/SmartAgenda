package com.example.agenda.infrastructure.sql.dao.event;

import com.example.agenda.common.persistence.DatabaseConfig;
import com.example.agenda.common.persistence.DatabaseConfigFactory;
import com.example.agenda.common.persistence.DatabaseConnection;
import com.example.agenda.event.model.Event;
import com.example.agenda.event.model.EventRepetition;
import org.assertj.core.api.SoftAssertions;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Execution(ExecutionMode.SAME_THREAD)
class EventDaoJDBCTest {

    private static final LocalDate REPETITION_DATE = LocalDate.of(2027, 1, 15);
    private static final LocalDateTime INITIAL_CREATION = LocalDateTime.of(2000, 1, 1, 0, 0);

    private DatabaseConnection databaseConnection;
    private Connection connection;
    private EventDaoJDBC eventDao;

    // @TestInstance(TestInstance.Lifecycle.PER_CLASS) so setUpDatabase can be non-static
    @BeforeAll
    void setUpDatabase() throws Exception {
        String propertiesPath = Path
                .of(Objects.requireNonNull(getClass().getResource("/application-h2.properties"))
                        .toURI())
                .toString();

        DatabaseConfig config = new DatabaseConfigFactory()
                .createConfigFromProperties(propertiesPath, "h2");

        databaseConnection = new DatabaseConnection(config);
        connection = databaseConnection.getConnection();

        Path schemaPath = Path.of("src/main/java/com/example/agenda/infrastructure/sql/smart-agenda-drop-create-schema.sql");
        String schema = Files.readString(schemaPath);

        // Adapt MySQL Workbench syntax while retaining the original schema definitions.
        String h2Schema = simplifySchemaScript(schema);

        try (StringReader reader = new StringReader(h2Schema)) {
            RunScript.execute(connection, reader);
        }

        eventDao = new EventDaoJDBC(databaseConnection);
        eventDao.deleteAll();
    }

    private String simplifySchemaScript(String schema) {
        return schema
                .replaceAll("(?m)^SET (?:@OLD_|SQL_MODE|FOREIGN_KEY_CHECKS|UNIQUE_CHECKS).*;", "")
                .replaceAll("(?m)^(?:SHOW WARNINGS|START TRANSACTION);", "")
                .replaceAll("\\s+DEFAULT CHARACTER SET\\s*(?:=\\s*)?utf8mb3", "")
                .replace("USE `smartagenda`", "SET SCHEMA `smartagenda`")
                .replace("ENGINE = InnoDB", "")
                .replace(" VISIBLE;", ";");
    }

    @BeforeEach
    void beginTransaction() throws SQLException {
        connection.setAutoCommit(false);
    }

    @AfterEach
    void rollbackTransaction() throws SQLException {
        connection.rollback();
    }

    @AfterAll
    void closeDatabase() {
        if (databaseConnection != null) {
            databaseConnection.closeConnection();
        }
    }

    @Test
    void savePersistsEventAndReturnsGeneratedFields() throws SQLException {
        Event event = newEvent("Prepare meeting", EventRepetition.CUSTOM, Optional.of(REPETITION_DATE));
        LocalDateTime beforeSave = LocalDateTime.now().minusSeconds(1);

        Event saved = eventDao.save(event);

        assertThat(saved).isSameAs(event);
        assertThat(saved.getId()).isPositive();
        assertThat(saved.getCreatedOn()).isAfterOrEqualTo(beforeSave).isNotEqualTo(INITIAL_CREATION);
        assertStoredEvent(saved);
    }

    @Test
    void findByIdReturnsStoredEvent() {
        Event saved = eventDao.save(newEvent("Find me", EventRepetition.ANUAL, Optional.of(REPETITION_DATE)));

        assertThat(eventDao.findById(saved.getId())).contains(saved);
    }

    @Test
    void findAllReturnsEveryStoredEvent() {
        Event first = eventDao.save(newEvent("First", EventRepetition.CUSTOM, Optional.of(REPETITION_DATE)));
        Event second = eventDao.save(newEvent("Second", EventRepetition.NONE, Optional.empty()));

        assertThat(eventDao.findAll()).containsExactlyInAnyOrder(first, second);
    }

    @Test
    void updatePersistsAllEditableFieldsAndPreservesCreationDate() throws SQLException {
        Event original = eventDao.save(newEvent("Original title", EventRepetition.NONE, Optional.empty()));
        Event updated = new Event(original.getId(), EventRepetition.CUSTOM, original.getRepetitionDate(), "Updated title", original.getCreatedOn());
        updated.setId(original.getId());
        updated.setRepetitionDate(Optional.of(REPETITION_DATE));

        assertThat(eventDao.update(updated)).isEqualTo(updated);
        assertStoredEvent(updated);
        assertThat(eventDao.findById(original.getId())).contains(updated);
    }

    @Test
    void deleteRemovesOnlySelectedEvent() {
        Event selected = eventDao.save(newEvent("Delete me", EventRepetition.CUSTOM, Optional.of(REPETITION_DATE)));
        Event other = eventDao.save(newEvent("Keep me", EventRepetition.NONE, Optional.empty()));

        eventDao.delete(selected);

        assertThat(eventDao.findById(selected.getId())).isEmpty();
        assertThat(eventDao.findById(other.getId())).contains(other);

        List<Event> allEvents = eventDao.findAll();
        assertThat(allEvents).containsExactly(other);
    }

    @ParameterizedTest
    @CsvSource({
            "0, NONE, false",
            "1, ANUAL, true",
            "2, CUSTOM, true"
    })
    void findByIdMapsAllColumnsFromSql(int repetitionCode, EventRepetition repetitionType,
                                      boolean hasRepetitionDate) throws SQLException {
        int id = 1000;
        Optional<LocalDate> repetitionDate = hasRepetitionDate ? Optional.of(REPETITION_DATE) : Optional.empty();
        String sql = """
                INSERT INTO events (id, repetition_type, repetition_date, text_title, date_creation)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.setInt(2, repetitionCode);
            if (hasRepetitionDate) {
                statement.setTimestamp(3, Timestamp.valueOf(REPETITION_DATE.atStartOfDay()));
            } else {
                statement.setNull(3, Types.TIMESTAMP);
            }
            statement.setString(4, "Seeded event");
            statement.setTimestamp(5, Timestamp.valueOf(INITIAL_CREATION));
            statement.executeUpdate();
        }

        Event expected = newEvent("Seeded event", repetitionType, repetitionDate);
        expected.setId(id);

        assertThat(eventDao.findById(id)).contains(expected);
    }

    private Event newEvent(String title, EventRepetition repetitionType, Optional<LocalDate> repetitionDate) {
        return new Event(0, repetitionType, repetitionDate, title, INITIAL_CREATION);
    }

    private void assertStoredEvent(Event expected) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM events WHERE id = ?")) {
            statement.setInt(1, expected.getId());
            try (ResultSet row = statement.executeQuery()) {
                assertThat(row.next()).isTrue();
                Timestamp storedRepetitionDate = row.getTimestamp("repetition_date");

                SoftAssertions softly = new SoftAssertions();
                softly.assertThat(row.getInt("id")).as("id").isEqualTo(expected.getId());
                softly.assertThat(row.getString("text_title")).as("title").isEqualTo(expected.getTitle());
                softly.assertThat(row.getObject("repetition_type", Integer.class))
                        .as("repetition type").isEqualTo(expected.getRepetitionType().ordinal());
                softly.assertThat(Optional.ofNullable(storedRepetitionDate).map(Timestamp::toLocalDateTime))
                        .as("repetition date").isEqualTo(expected.getRepetitionDate().map(LocalDate::atStartOfDay));
                softly.assertThat(row.getTimestamp("date_creation").toLocalDateTime())
                        .as("creation date").isEqualTo(expected.getCreatedOn());
                softly.assertAll();

                assertThat(row.next()).isFalse();
            }
        }
    }
}
