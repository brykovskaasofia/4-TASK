package ru.university.brykovskaya.Config;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import ru.university.brykovskaya.Exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SchemaInitializer {

    public static void run(String dbFile) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
            ScriptUtils.executeSqlScript(conn, new ClassPathResource("schema.sql"));
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось создать таблицу: " + e.getMessage(), e);
        }
    }
}
