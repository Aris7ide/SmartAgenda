package com.example.agenda.infrastructure.sql.dao.task;

import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.Status;
import com.example.agenda.task.model.Task;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public final class TaskRowMapper {
    private TaskRowMapper() {}

    public static Task map(ResultSet resultSet) throws SQLException {
        return new Task(
                resultSet.getInt("id"),
                resultSet.getString("text_title"),
                resultSet.getString("text_content"),
                Priority.values()[resultSet.getInt("priority")],
                Optional.ofNullable(resultSet.getTimestamp("date_proximity")).map(Timestamp::toLocalDateTime),
                resultSet.getTimestamp("date_creation").toLocalDateTime(),
                Status.values()[resultSet.getInt("status")]
        );
    }
}
