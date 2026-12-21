package ru.university.brykovskaya.Service;

import org.springframework.stereotype.Service;
import ru.university.brykovskaya.Api.SubscriberRequest;
import ru.university.brykovskaya.Exception.SubscriberNotFoundException;
import ru.university.brykovskaya.Model.PhoneBook;
import ru.university.brykovskaya.Model.Subscriber;
import ru.university.brykovskaya.Repository.DatabaseRepository;

import java.util.List;

@Service
public class SubscriberService {

    private final DatabaseRepository repository;

    public SubscriberService(DatabaseRepository repository) {
        this.repository = repository;
    }

    public List<Subscriber> getAll() {
        return repository.findAll();
    }

    public Subscriber getById(int id) {
        return repository.findAll().stream()
                .filter(subscriber -> subscriber.getId() == id)
                .findFirst()
                .orElseThrow(() -> new SubscriberNotFoundException(id));
    }

    public Subscriber create(SubscriberRequest request) {
        var data = prepare(request);

        var subscriber = new Subscriber(
                data.getSurname(),
                data.getName(),
                data.getPhone1(),
                data.getPhone2(),
                data.getPhone3()
        );

        repository.insert(subscriber);
        return subscriber;
    }

    public Subscriber update(int id, SubscriberRequest request) {
        var data = prepare(request);
        getById(id);

        var subscriber = new Subscriber(
                id,
                data.getSurname(),
                data.getName(),
                data.getPhone1(),
                data.getPhone2(),
                data.getPhone3()
        );

        repository.update(subscriber);
        return subscriber;
    }

    public void deleteById(int id) {
        getById(id);
        repository.delete(id);
    }

    public List<Subscriber> search(String surname, String phone) {
        if (surname != null && !surname.isBlank()) {
            return repository.findBySurname(surname.trim());
        }
        if (phone != null && !phone.isBlank()) {
            return repository.findByPhone(phone.trim());
        }
        return repository.findAll();
    }

    private SubscriberRequest prepare(SubscriberRequest request) {
        var data = new SubscriberRequest();
        data.setSurname(clean(request.getSurname()));
        data.setName(clean(request.getName()));
        data.setPhone1(clean(request.getPhone1()));
        data.setPhone2(clean(request.getPhone2()));
        data.setPhone3(clean(request.getPhone3()));

        PhoneBook.checkData(data.getSurname(), data.getPhone1());
        return data;
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
