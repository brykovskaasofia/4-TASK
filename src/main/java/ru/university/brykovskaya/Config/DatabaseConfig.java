package ru.university.brykovskaya.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.university.brykovskaya.Repository.DatabaseRepository;

@Configuration
public class DatabaseConfig {

    @Bean
    public DatabaseRepository databaseRepository(@Value("${phonebook.db-file}") String dbFile) {
        return new DatabaseRepository(dbFile);
    }
}