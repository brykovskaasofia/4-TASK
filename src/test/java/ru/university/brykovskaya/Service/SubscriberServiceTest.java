package ru.university.brykovskaya.Service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.university.brykovskaya.Api.SubscriberRequest;
import ru.university.brykovskaya.Config.SchemaInitializer;
import ru.university.brykovskaya.Exception.SubscriberDataException;
import ru.university.brykovskaya.Exception.SubscriberNotFoundException;
import ru.university.brykovskaya.Repository.DatabaseRepository;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class SubscriberServiceTest {

    @TempDir
    Path tempDir;

    private SubscriberService service;

    @BeforeEach
    public void setUp() {
        String dbFile = tempDir.resolve("test.db").toString();
        SchemaInitializer.run(dbFile);
        service = new SubscriberService(new DatabaseRepository(dbFile));
    }

    private SubscriberRequest request(String surname, String name,
                                      String phone1, String phone2, String phone3) {
        var request = new SubscriberRequest();
        request.setSurname(surname);
        request.setName(name);
        request.setPhone1(phone1);
        request.setPhone2(phone2);
        request.setPhone3(phone3);
        return request;
    }

    @Test
    public void createTrimsFieldsAndSetsId() {
        var created = service.create(request("  Иванов ", " Иван", " 111 ", null, null));

        assertTrue(created.getId() > 0);
        assertEquals("Иванов", created.getSurname());
        assertEquals("111", created.getPhone1());
        assertEquals("", created.getPhone2());
        assertEquals(1, service.getAll().size());
    }

    @Test
    public void createWithBlankSurnameThrowsException() {
        assertThrows(SubscriberDataException.class,
                () -> service.create(request("  ", "Иван", "111", "", "")));
    }

    @Test
    public void createWithBlankFirstPhoneThrowsException() {
        assertThrows(SubscriberDataException.class,
                () -> service.create(request("Иванов", "Иван", "", "222", "")));
    }

    @Test
    public void updateChangesSubscriber() {
        var created = service.create(request("Иванов", "Иван", "111", "", ""));

        service.update(created.getId(), request("Петров", "Пётр", "333", "444", ""));

        var loaded = service.getById(created.getId());
        assertEquals("Петров", loaded.getSurname());
        assertEquals("444", loaded.getPhone2());
    }

    @Test
    public void updateUnknownIdThrowsNotFound() {
        assertThrows(SubscriberNotFoundException.class,
                () -> service.update(999, request("Иванов", "Иван", "111", "", "")));
    }

    @Test
    public void deleteRemovesSubscriber() {
        var created = service.create(request("Иванов", "Иван", "111", "", ""));

        service.deleteById(created.getId());

        assertEquals(0, service.getAll().size());
    }

    @Test
    public void deleteUnknownIdThrowsNotFound() {
        assertThrows(SubscriberNotFoundException.class, () -> service.deleteById(999));
    }

    @Test
    public void searchBySurnameIgnoresCase() {
        service.create(request("Иванов", "Иван", "111", "", ""));
        service.create(request("Петров", "Пётр", "222", "", ""));

        var found = service.search("иВАНОВ", null);

        assertEquals(1, found.size());
        assertEquals("Иванов", found.get(0).getSurname());
    }

    @Test
    public void searchByPhoneChecksAllThreePhones() {
        service.create(request("Иванов", "Иван", "111", "222", "333"));
        service.create(request("Петров", "Пётр", "444", "", ""));

        assertEquals(1, service.search(null, "333").size());
        assertEquals(1, service.search("", "444").size());
        assertEquals(0, service.search(null, "999").size());
    }

    @Test
    public void searchWithoutParametersReturnsEveryone() {
        service.create(request("Иванов", "Иван", "111", "", ""));
        service.create(request("Петров", "Пётр", "222", "", ""));

        assertEquals(2, service.search(null, null).size());
        assertEquals(2, service.search("  ", " ").size());
    }
}