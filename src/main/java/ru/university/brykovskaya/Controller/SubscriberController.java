package ru.university.brykovskaya.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.brykovskaya.Api.SubscriberRequest;
import ru.university.brykovskaya.Model.Subscriber;
import ru.university.brykovskaya.Service.SubscriberService;

import java.util.List;

@RestController
@RequestMapping("/subscriber")
public class SubscriberController {

    private final SubscriberService subscriberService;

    public SubscriberController(SubscriberService subscriberService) {
        this.subscriberService = subscriberService;
    }

    @GetMapping("/all")
    public List<Subscriber> getAll() {
        return subscriberService.getAll();
    }

    @GetMapping("/search")
    public List<Subscriber> search(@RequestParam(required = false) String surname,
                                   @RequestParam(required = false) String phone) {
        return subscriberService.search(surname, phone);
    }

    @GetMapping("/{id}")
    public Subscriber getById(@PathVariable int id) {
        return subscriberService.getById(id);
    }

    @PostMapping
    public Subscriber create(@RequestBody SubscriberRequest request) {
        return subscriberService.create(request);
    }

    @PutMapping("/{id}")
    public Subscriber update(@PathVariable int id, @RequestBody SubscriberRequest request) {
        return subscriberService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        subscriberService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}