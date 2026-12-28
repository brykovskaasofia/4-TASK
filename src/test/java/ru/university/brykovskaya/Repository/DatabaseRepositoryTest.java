package ru.university.brykovskaya.Repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.university.brykovskaya.Config.SchemaInitializer;
import ru.university.brykovskaya.Exception.DatabaseException;
import ru.university.brykovskaya.Model.Subscriber;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseRepositoryTest {

    @TempDir
    Path tempDir;

    private DatabaseRepository createRepository() {
        String dbFile = tempDir.resolve("test.db").toString();
        SchemaInitializer.run(dbFile);
        return new DatabaseRepository(dbFile);
    }

    @Test
    public void insertAddsSubscriberAndSetsId() {
        DatabaseRepository repository = createRepository();
        Subscriber s = new Subscriber("Иванов", "Иван", "111", "", "");

        repository.insert(s);
        assertTrue(s.getId() > 0);

        var loaded = repository.findAll();
        assertEquals(1, loaded.size());
        assertEquals("Иванов", loaded.get(0).getSurname());
    }

    @Test
    public void updateChangesSubscriber() {
        DatabaseRepository repository = createRepository();
        Subscriber s = new Subscriber("Иванов", "Иван", "111", "", "");
        repository.insert(s);

        s.setPhone2("222");
        repository.update(s);

        assertEquals("222", repository.findAll().get(0).getPhone2());
    }

    @Test
    public void deleteRemovesSubscriber() {
        DatabaseRepository repository = createRepository();
        Subscriber s = new Subscriber("Иванов", "Иван", "111", "", "");
        repository.insert(s);

        repository.delete(s.getId());
        assertEquals(0, repository.findAll().size());
    }

    @Test
    public void deleteUnknownIdThrowsException() {
        DatabaseRepository repository = createRepository();
        assertThrows(DatabaseException.class, () -> repository.delete(999));
    }

    @Test
    public void findBySurnameIgnoresRussianCase() {
        DatabaseRepository repository = createRepository();
        repository.insert(new Subscriber("Иванов", "Иван", "111", "", ""));

        assertEquals(1, repository.findBySurname("иВАНОВ").size());
    }

    @Test
    public void findByPhoneChecksAllPhones() {
        DatabaseRepository repository = createRepository();
        repository.insert(new Subscriber("Иванов", "Иван", "111", "222", "333"));

        assertEquals(1, repository.findByPhone("333").size());
    }

    @Test
    public void findAllSortsBySurname() {
        DatabaseRepository repository = createRepository();
        repository.insert(new Subscriber("петров", "Пётр", "222", "", ""));
        repository.insert(new Subscriber("Иванов", "Иван", "111", "", ""));

        assertEquals("Иванов", repository.findAll().get(0).getSurname());
    }
}