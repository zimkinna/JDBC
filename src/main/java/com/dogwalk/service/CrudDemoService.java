package com.dogwalk.service;

import com.dogwalk.dao.*;
import com.dogwalk.db.ConnectionManager;
import com.dogwalk.model.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class CrudDemoService {

    private final OwnerDao ownerDao = new OwnerDao();
    private final BreedDao breedDao = new BreedDao();
    private final WalkerDao walkerDao = new WalkerDao();
    private final DogDao dogDao = new DogDao();
    private final ApplicationDao applicationDao = new ApplicationDao();
    private final UploadDao uploadDao = new UploadDao();

    public void demoCreate() throws SQLException {
        System.out.println("=== CREATE — Создание записей ===");

        Owner owner = new Owner("test@dogwalk.ru", "Тестов", "Тест", "Тестович", "89990001122");
        ownerDao.insert(owner);
        System.out.printf("Создан владелец: email='%s', %s%n", owner.getMail(), owner.getFullName());

        Breed breed = new Breed("Мопс", "маленькая", "короткая");
        breedDao.insert(breed);
        System.out.printf("Создана порода: '%s'%n", breed.getTitle());

        Dog dog = new Dog(0, owner.getMail(), breed.getTitle(), "Барсик", (short) 2,
                "Дружелюбный, активный", "Нет");
        int regNum = dogDao.insert(dog);
        System.out.printf("Создана собака: №%d, кличка='%s', возраст=%d%n",
                regNum, dog.getName(), dog.getAge());

        Walker walker = new Walker(0, "Студент, стаж 2 года", BigDecimal.valueOf(350.00),
                "пн-пт 16:00-20:00, сб-вс 10:00-15:00");
        int walkerId = walkerDao.insert(walker);
        System.out.printf("Создан выгульщик: id=%d, ставка=%.2f₽/ч%n", walkerId, walker.getRate());

        Application app = new Application(0, regNum, walkerId,
                LocalDate.now().plusDays(1), LocalTime.of(10, 0),
                60, BigDecimal.valueOf(350.00));
        int appId = applicationDao.insert(app);
        System.out.printf("Создана заявка: №%d, дата=%s, стоимость=%.2f₽%n",
                appId, app.getApplicationDate(), app.getCost());

        Upload upload = new Upload(0, appId,
                "Маршрут: от дома до парка и обратно",
                "Прогулка прошла отлично, собака активна",
                "не начато");
        int uploadId = uploadDao.insert(upload);
        System.out.printf("Создан отчёт: id=%d, статус='%s'%n", uploadId, upload.getReleaseStatus());

        System.out.println();
    }

    public void demoRead() throws SQLException {
        System.out.println("=== READ — Чтение данных ===");

        System.out.println("Все владельцы:");
        System.out.printf("%-30s %-20s %-15s%n", "Email", "ФИО", "Телефон");
        for (Owner o : ownerDao.findAll()) {
            System.out.printf("%-30s %-20s %-15s%n",
                    o.getMail(), o.getFullName(), o.getPhoneNumber());
        }

        System.out.println("\nВсе породы:");
        System.out.printf("%-22s %-12s %-12s%n", "Порода", "Размер", "Шерсть");
        for (Breed b : breedDao.findAll()) {
            System.out.printf("%-22s %-12s %-12s%n",
                    b.getTitle(), b.getSize(), b.getWoolLength());
        }

        System.out.println("\nВсе выгульщики:");
        System.out.printf("%-6s %-40s %-12s %-30s%n", "ID", "Опыт", "Ставка", "Свободное время");
        for (Walker w : walkerDao.findAll()) {
            System.out.printf("%-6d %-40s %-12.2f %-30s%n",
                    w.getId(), w.getWorkExperience(), w.getRate(), w.getFreeHours());
        }

        System.out.println("\nВсе собаки:");
        System.out.printf("%-6s %-15s %-6s %-22s %-30s%n", "№", "Кличка", "Возраст", "Порода", "Владелец");
        for (Dog d : dogDao.findAll()) {
            System.out.printf("%-6d %-15s %-6d %-22s %-30s%n",
                    d.getRegistrationNumber(), d.getName(), d.getAge(),
                    d.getBreedTitle(), d.getOwnerMail());
        }

        System.out.println("\nВсе заявки:");
        System.out.printf("%-6s %-6s %-6s %-12s %-10s %-8s %-10s%n",
                "№", "Собака", "Выгул", "Дата", "Время", "Мин", "Стоимость");
        for (Application a : applicationDao.findAll()) {
            System.out.printf("%-6d %-6d %-6d %-12s %-10s %-8d %-10.2f%n",
                    a.getRecordNumber(), a.getDogRegistrationNumber(), a.getWalkerId(),
                    a.getApplicationDate(), a.getApplicationTime(),
                    a.getDurationMinutes(), a.getCost());
        }

        System.out.println("\nВсе отчёты:");
        System.out.printf("%-6s %-6s %-20s %-15s%n", "ID", "Заявка", "Статус", "Маршрут (первые 20 симв.)");
        for (Upload u : uploadDao.findAll()) {
            String route = u.getRouteTrack().length() > 20 ? u.getRouteTrack().substring(0, 20) + "…" : u.getRouteTrack();
            System.out.printf("%-6d %-6d %-20s %-15s%n",
                    u.getUploadId(), u.getRecordNumber(), u.getReleaseStatus(), route);
        }

        System.out.println("\nПоиск владельца по email='abc@mail.ru':");
        ownerDao.findByMail("abc@mail.ru").ifPresentOrElse(
                o -> System.out.println(o),
                () -> System.out.println("Не найден")
        );

        System.out.println("\nПоиск собаки по регистрационному номеру=1:");
        dogDao.findByRegistrationNumber(1).ifPresentOrElse(
                d -> System.out.println(d),
                () -> System.out.println("Не найдена")
        );

        System.out.println();
    }

    public void demoUpdate() throws SQLException {
        System.out.println("=== UPDATE — Обновление данных ===");

        ownerDao.findByMail("hook@yandex.ru").ifPresent(o -> {
            String oldSurname = o.getSurname();
            o.setSurname("Волков");
            o.setName("Евгений");
            try {
                boolean ok = ownerDao.update(o);
                System.out.printf("Обновлён владелец: '%s' → '%s %s' (успех=%b)%n",
                        oldSurname, o.getSurname(), o.getName(), ok);
            } catch (SQLException e) {
                System.out.println("Ошибка обновления: " + e.getMessage());
            }
        });

        walkerDao.findById(2).ifPresent(w -> {
            BigDecimal oldRate = w.getRate();
            BigDecimal newRate = oldRate.multiply(BigDecimal.valueOf(1.2));
            try {
                boolean ok = walkerDao.updateRate(w.getId(), newRate);
                w.setRate(newRate);
                System.out.printf("Повышена ставка выгульщика id=%d: %.2f → %.2f (успех=%b)%n",
                        w.getId(), oldRate, newRate, ok);
            } catch (SQLException e) {
                System.out.println("Ошибка обновления: " + e.getMessage());
            }
        });

        System.out.println();
    }

    public void demoDelete() throws SQLException {
        System.out.println("=== DELETE — Удаление данных ===");

        Owner tempOwner = new Owner("temp@delete.me", "Удалов", "Временный", "Тестович", "80000000000");
        ownerDao.insert(tempOwner);

        Dog tempDog = new Dog(0, tempOwner.getMail(), "Такса", "Временный", (short) 1,
                "Тестовая собака", "Нет");
        int tempDogId = dogDao.insert(tempDog);

        Application tempApp = new Application(0, tempDogId, 1,
                LocalDate.now(), LocalTime.NOON, 30, BigDecimal.valueOf(100.00));
        int tempAppId = applicationDao.insert(tempApp);

        System.out.printf("Созданы тестовые данные: владелец='%s', собака №%d, заявка №%d%n",
                tempOwner.getMail(), tempDogId, tempAppId);

        boolean appDeleted = applicationDao.delete(tempAppId);
        System.out.printf("Удалена заявка №%d (успех=%b)%n", tempAppId, appDeleted);

        boolean dogDeleted = dogDao.delete(tempDogId);
        System.out.printf("Удалена собака №%d (успех=%b)%n", tempDogId, dogDeleted);

        boolean ownerDeleted = ownerDao.delete(tempOwner.getMail());
        System.out.printf("Удалён владелец '%s' (успех=%b)%n", tempOwner.getMail(), ownerDeleted);

        System.out.println();
    }

    public void demoBatchInsert() throws SQLException {
        System.out.println("=== BATCH INSERT — Массовая вставка ===");

        Owner owner = ownerDao.findByMail("def@mail.ru").orElseThrow();
        String[] dogNames = {"Рекс", "Бим", "Джек", "Лаки", "Макс"};
        String[] breeds = {"Лабрадор", "Корги", "Такса", "Корги", "Лабрадор"};
        short[] ages = {3, 5, 2, 4, 1};

        String sql = "INSERT INTO dogs (mail, title, age, characteristics_features, medical_contraindications) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (int i = 0; i < dogNames.length; i++) {
                ps.setString(1, owner.getMail());
                ps.setString(2, breeds[i]);
                ps.setShort(3, ages[i]);
                ps.setString(4, "Хорошая собака");
                ps.setString(5, "");
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            conn.commit();
            System.out.printf("Вставлено %d собак для владельца '%s' (batch)%n", results.length, owner.getMail());
        }

        System.out.println();
    }

    public void demoTransaction() throws SQLException {
        System.out.println("=== TRANSACTION — Создание заявки с проверкой ===");

        System.out.println("Создание заявки: собака №1, выгульщик №5, 2026-04-09 10:00, 60 мин, 450₽");

        try {
            int appId = applicationDao.createApplicationWithCheck(
                    1, 5,
                    LocalDate.of(2026, 4, 9),
                    LocalTime.of(10, 0),
                    60,
                    BigDecimal.valueOf(450.00)
            );
            System.out.printf("Заявка создана! №%d%n", appId);

            System.out.println("\nПопытка создать конфликтующую заявку (тот же выгульщик, пересечение времени)...");
            try {
                applicationDao.createApplicationWithCheck(
                        2, 5,
                        LocalDate.of(2026, 4, 9),
                        LocalTime.of(10, 30),
                        60,
                        BigDecimal.valueOf(500.00)
                );
            } catch (SQLException e) {
                System.out.printf("Ожидаемая ошибка: %s%n", e.getMessage());
            }
        } catch (SQLException e) {
            System.out.printf("Ошибка: %s%n", e.getMessage());
        }

        System.out.println();
    }

    public static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}