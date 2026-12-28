package ru.university.brykovskaya;

import ru.university.brykovskaya.Config.SchemaInitializer;
import ru.university.brykovskaya.Controller.ConsoleMenu;
import ru.university.brykovskaya.Repository.DatabaseRepository;

public class Main {
    public static void main(String[] args) {
        String dbFile = "phonebook.db";
        SchemaInitializer.run(dbFile);
        DatabaseRepository repository = new DatabaseRepository(dbFile);
        ConsoleMenu menu = new ConsoleMenu(repository);
        menu.start();
    }
}