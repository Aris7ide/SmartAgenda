package com.example.agenda.infrastructure.sql.dao.event;

import com.example.agenda.common.persistence.DatabaseConfig;
import com.example.agenda.common.persistence.DatabaseConfigFactory;
import com.example.agenda.common.persistence.DatabaseConnection;
import org.h2.tools.RunScript;
import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.Status;
import com.example.agenda.task.model.Task;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Execution(ExecutionMode.SAME_THREAD)
class EvenTaskDaoJDBCTestTest {

    private static final LocalDateTime INITIAL_CREATION = LocalDateTime.of(2000, 1, 1, 0, 0);

    private DatabaseConnection databaseConnection;
    private Connection connection;
    private EventTaskDaoJDBC eventTaskDao;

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

        eventTaskDao = new EventTaskDaoJDBC(databaseConnection);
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
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO events (id, text_title) VALUES (10, 'Meeting'), (11, 'Review')");
            statement.executeUpdate("""
                    INSERT INTO tasks (id, priority, status, text_title, text_content, date_proximity, date_creation)
                    VALUES (20, 0, 1, 'Prepare', 'Write agenda', '2027-01-15 09:30:00', '2000-01-01 00:00:00'),
                           (21, 2, 0, 'Invite', 'Send emails', NULL, '2000-01-01 00:00:00'),
                           (22, 1, 1, 'Review', 'Read notes', NULL, '2000-01-01 00:00:00')
                    """);
        }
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
    void addTaskPersistsAssociation() throws SQLException {
        assertThat(eventTaskDao.addTask(10, 20)).isTrue();

        String sql = "SELECT date_creation FROM event_tasks WHERE events_id = 10 AND tasks_id = 20";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            assertThat(row.next()).isTrue();
            assertThat(row.getTimestamp("date_creation")).isNotNull();
        }
    }

    @Test
    void existsChecksBothEventAndTask() {
        eventTaskDao.addTask(10, 20);
        eventTaskDao.addTask(11, 21);

        assertThat(eventTaskDao.exists(10, 20)).isTrue();
        assertThat(eventTaskDao.exists(10, 21)).isFalse();
    }

    @Test
    void removeTaskDeletesOnlySelectedAssociation() {
        eventTaskDao.addTask(10, 20);
        eventTaskDao.addTask(10, 21);
        eventTaskDao.addTask(11, 20);

        assertThat(eventTaskDao.removeTask(10, 20)).isTrue();

        assertThat(eventTaskDao.exists(10, 20)).isFalse();
        assertThat(eventTaskDao.exists(10, 21)).isTrue();
        assertThat(eventTaskDao.exists(11, 20)).isTrue();
    }

    @Test
    void findTasksByEventIdMapsAllColumnsForSelectedEvent() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO event_tasks (events_id, tasks_id) VALUES (10, 20), (10, 21), (11, 22)");
        }

        Task prepare = new Task(20, "Prepare", "Write agenda", Priority.HIGH,
                Optional.of(LocalDateTime.of(2027, 1, 15, 9, 30)), INITIAL_CREATION, Status.NOT_COMPLETED);
        Task invite = new Task(21, "Invite", "Send emails", Priority.LOW,
                Optional.empty(), INITIAL_CREATION, Status.COMPLETED);

        assertThat(eventTaskDao.findTasksByEventId(10)).containsExactlyInAnyOrder(prepare, invite);
    }
}
