package ru.university.brykovskaya.Controller;

import ru.university.brykovskaya.Model.PhoneBook;
import ru.university.brykovskaya.Exception.BusinessException;
import ru.university.brykovskaya.Exception.SubscriberNotFoundException;
import ru.university.brykovskaya.Model.Subscriber;
import ru.university.brykovskaya.Repository.DatabaseRepository;
import java.util.Scanner;
import java.util.List;

public class ConsoleMenu {
    private DatabaseRepository repository;
    private Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(DatabaseRepository repository) {
        this.repository = repository;
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine();
            try {
                if (choice.equals("1")) {
                    showAll();
                } else if (choice.equals("2")) {
                    addSubscriber();
                } else if (choice.equals("3")) {
                    deleteSubscriber();
                } else if (choice.equals("4")) {
                    editSubscriber();
                } else if (choice.equals("5")) {
                    searchBySurname();
                } else if (choice.equals("6")) {
                    searchByPhone();
                } else if (choice.equals("0")) {
                    running = false;
                } else {
                    System.out.println("Неверный пункт меню");
                }
            } catch (BusinessException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
        System.out.println("Программа завершена");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== Телефонный справочник ===");
        System.out.println("1. Показать всех абонентов");
        System.out.println("2. Добавить абонента");
        System.out.println("3. Удалить абонента");
        System.out.println("4. Редактировать абонента");
        System.out.println("5. Найти по фамилии");
        System.out.println("6. Найти по номеру телефона");

        System.out.println("0. Выход");
        System.out.print("Выберите пункт: ");
    }

    private List<Subscriber> showAll() {
        List<Subscriber> subscribers = repository.findAll();
        if (subscribers.isEmpty()) {
            System.out.println("Справочник пуст");
            return subscribers;
        }
        int number = 1;
        for (Subscriber subscriber : subscribers) {
            System.out.println(number + ". " + subscriber);
            number++;
        }
        return subscribers;
    }

    private Subscriber getByNumber(List<Subscriber> subscribers, int number) {
        if (number < 1 || number > subscribers.size()) {
            throw new SubscriberNotFoundException(number);
        }
        return subscribers.get(number - 1);
    }

    private void addSubscriber() {
        System.out.print("Фамилия: ");
        String surname = scanner.nextLine();
        System.out.print("Имя: ");
        String name = scanner.nextLine();
        System.out.print("Телефон 1: ");
        String phone1 = scanner.nextLine();
        System.out.print("Телефон 2 (можно пропустить, нажав Enter): ");
        String phone2 = scanner.nextLine();
        System.out.print("Телефон 3 (можно пропустить, нажав Enter): ");
        String phone3 = scanner.nextLine();

        try {
            Subscriber subscriber = new Subscriber(surname, name, phone1, phone2, phone3);
            PhoneBook.checkData(surname, phone1);
            repository.insert(subscriber);
            System.out.println("Абонент добавлен");
        } catch (BusinessException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void deleteSubscriber() {
        List<Subscriber> subscribers = showAll();
        if (subscribers.isEmpty()) {
            return;
        }
        System.out.print("Введите номер абонента для удаления: ");
        String text = scanner.nextLine();
        try {
            int number = Integer.parseInt(text);
            Subscriber subscriber = getByNumber(subscribers, number);
            repository.delete(subscriber.getId());
            System.out.println("Абонент удалён");
        } catch (NumberFormatException e) {
            System.out.println("Нужно ввести число");
        } catch (BusinessException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void editSubscriber() {
        List<Subscriber> subscribers = showAll();
        if (subscribers.isEmpty()) {
            return;
        }
        System.out.print("Введите номер абонента для редактирования: ");
        String text = scanner.nextLine();
        try {
            int number = Integer.parseInt(text);
            Subscriber old = getByNumber(subscribers, number);

            System.out.println("Чтобы не менять поле, просто нажмите Enter.");
            System.out.println("Чтобы очистить телефон 2 или 3, введите знак -");

            System.out.print("Фамилия (" + old.getSurname() + "): ");
            String surname = scanner.nextLine();
            if (surname.isEmpty()) {
                surname = old.getSurname();
            }

            System.out.print("Имя (" + old.getName() + "): ");
            String name = scanner.nextLine();
            if (name.isEmpty()) {
                name = old.getName();
            }

            System.out.print("Телефон 1 (" + old.getPhone1() + "): ");
            String phone1 = scanner.nextLine();
            if (phone1.isEmpty()) {
                phone1 = old.getPhone1();
            }

            System.out.print("Телефон 2 (" + old.getPhone2() + "): ");
            String phone2 = scanner.nextLine();
            if (phone2.isEmpty()) {
                phone2 = old.getPhone2();
            } else if (phone2.equals("-")) {
                phone2 = "";
            }

            System.out.print("Телефон 3 (" + old.getPhone3() + "): ");
            String phone3 = scanner.nextLine();
            if (phone3.isEmpty()) {
                phone3 = old.getPhone3();
            } else if (phone3.equals("-")) {
                phone3 = "";
            }

            PhoneBook.checkData(surname, phone1);
            repository.update(new Subscriber(old.getId(), surname, name, phone1, phone2, phone3));
            System.out.println("Данные абонента изменены");
        } catch (NumberFormatException e) {
            System.out.println("Нужно ввести число");
        } catch (BusinessException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void searchBySurname() {
        System.out.print("Введите фамилию: ");
        String surname = scanner.nextLine();
        List<Subscriber> found = repository.findBySurname(surname);
        if (found.isEmpty()) {
            System.out.println("Никого не найдено");
            return;
        }
        System.out.println("Найдено абонентов: " + found.size());
        for (Subscriber subscriber : found) {
            System.out.println(subscriber);
        }
    }

    private void searchByPhone() {
        System.out.print("Введите номер телефона: ");
        String phone = scanner.nextLine();
        List<Subscriber> found = repository.findByPhone(phone);
        if (found.isEmpty()) {
            System.out.println("Никого не найдено");
            return;
        }
        System.out.println("Найдено абонентов: " + found.size());
        for (Subscriber subscriber : found) {
            System.out.println(subscriber);
        }
    }
}