package com.example.agenda.infrastructure.sql.dao.task;

import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.Status;
import com.example.agenda.common.persistence.DatabaseConnection;
import com.example.agenda.common.persistence.DatabaseConfig;
import com.example.agenda.common.persistence.DatabaseConfigFactory;
import com.example.agenda.task.model.Task;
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
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Execution(ExecutionMode.SAME_THREAD)
class TaskDaoJDBCTest {

    private final LocalDateTime DUE_DATE = LocalDateTime.of(2027, 1, 15, 14, 30);
    private final LocalDateTime INITIAL_CREATION = LocalDateTime.of(2000, 1, 1, 0, 0);
    private DatabaseConnection databaseConnection;
    private Connection connection;
    private TaskDaoJDBC taskDao;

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

        taskDao = new TaskDaoJDBC(databaseConnection);
        taskDao.deleteAll();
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
    void savePersistsTaskAndReturnsGeneratedFields() throws SQLException {
        Task task = newTask("Prepare meeting", Optional.of(DUE_DATE));
        LocalDateTime beforeSave = LocalDateTime.now().minusSeconds(1);

        Task saved = taskDao.save(task);

        assertThat(saved).isSameAs(task);
        assertThat(saved.getId()).isPositive();
        assertThat(saved.getCreatedOn()).isAfterOrEqualTo(beforeSave).isNotEqualTo(INITIAL_CREATION);
        assertStoredTask(saved);
    }

    @Test
    void findByIdReturnsStoredTask() {
        Task saved = taskDao.save(newTask("Find me", Optional.of(DUE_DATE)));

        assertThat(taskDao.findById(saved.getId())).contains(saved);
    }

    @Test
    void findAllReturnsEveryStoredTask() {
        Task first = taskDao.save(newTask("First", Optional.of(DUE_DATE)));
        Task second = taskDao.save(newTask("Second", Optional.empty()));

        assertThat(taskDao.findAll()).containsExactlyInAnyOrder(first, second);
    }

    @Test
    void updatePersistsAllEditableFieldsAndPreservesCreationDate() throws SQLException {
        Task original = taskDao.save(newTask("Original title", Optional.empty()));
        Task updated = new Task(original.getId(), "Updated title", "Updated description", Priority.LOW,
                Optional.of(DUE_DATE), original.getCreatedOn(), Status.COMPLETED);

        assertThat(taskDao.update(updated)).isEqualTo(updated);
        assertStoredTask(updated);
        assertThat(taskDao.findById(original.getId())).contains(updated);
    }

    @Test
    void deleteRemovesOnlySelectedTask() {
        Task selected = taskDao.save(newTask("Delete me", Optional.of(DUE_DATE)));
        Task other = taskDao.save(newTask("Keep me", Optional.empty()));

        taskDao.delete(selected);

        assertThat(taskDao.findById(selected.getId())).isEmpty();
        assertThat(taskDao.findById(other.getId())).contains(other);
        assertThat(taskDao.findAll()).containsExactly(other);
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0, HIGH, COMPLETED, true",
            "1, 1, MEDIUM, NOT_COMPLETED, false",
            "2, 0, LOW, COMPLETED, true"
    })
    void findByIdMapsAllColumnsFromSql(int priorityCode, int statusCode, Priority priority, Status status,
                                         boolean hasDueDate) throws SQLException {
        Optional<LocalDateTime> dueDate = hasDueDate ? Optional.of(DUE_DATE) : Optional.empty();
        String sql = """
                INSERT INTO tasks (id, priority, status, text_title, text_content, date_proximity, date_creation)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, 1000);
            statement.setInt(2, priorityCode);
            statement.setInt(3, statusCode);
            statement.setString(4, "Seeded task");
            statement.setString(5, "Seeded description");
            statement.setTimestamp(6, dueDate.map(Timestamp::valueOf).orElse(null));
            statement.setTimestamp(7, Timestamp.valueOf(INITIAL_CREATION));
            statement.executeUpdate();
        }

        Task expected = new Task(1000, "Seeded task", "Seeded description", priority,
                dueDate, INITIAL_CREATION, status);

        assertThat(taskDao.findById(1000)).contains(expected);
    }

    private Task newTask(String title, Optional<LocalDateTime> dueDate) {
        return new Task(0, title, "Task description", Priority.HIGH, dueDate,
                INITIAL_CREATION, Status.NOT_COMPLETED);
    }

    private void assertStoredTask(Task expected) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM tasks WHERE id = ?")) {
            statement.setInt(1, expected.getId());
            try (ResultSet row = statement.executeQuery()) {
                assertThat(row.next()).isTrue();
                Timestamp storedDueDate = row.getTimestamp("date_proximity");

                SoftAssertions softly = new SoftAssertions();
                softly.assertThat(row.getInt("id")).as("id").isEqualTo(expected.getId());
                softly.assertThat(row.getString("text_title")).as("title").isEqualTo(expected.getTitle());
                softly.assertThat(row.getString("text_content")).as("description").isEqualTo(expected.getDescription());
                softly.assertThat(row.getInt("priority")).as("priority").isEqualTo(expected.getPriority().ordinal());
                softly.assertThat(row.getInt("status")).as("status").isEqualTo(expected.getStatus().ordinal());
                softly.assertThat(Optional.ofNullable(storedDueDate).map(Timestamp::toLocalDateTime))
                        .as("due date").isEqualTo(expected.getDueDate());
                softly.assertThat(row.getTimestamp("date_creation").toLocalDateTime())
                        .as("creation date").isEqualTo(expected.getCreatedOn());
                softly.assertAll();

                assertThat(row.next()).isFalse();
            }
        }
    }
}
