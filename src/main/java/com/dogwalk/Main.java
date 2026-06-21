package com.dogwalk;

import com.dogwalk.db.ConnectionManager;
import com.dogwalk.db.SchemaInitializer;
import com.dogwalk.service.BusinessQueryService;
import com.dogwalk.service.CrudDemoService;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final CrudDemoService crudDemo = new CrudDemoService();
    private static final BusinessQueryService bizQuery = new BusinessQueryService();

    public static void main(String[] args) {
        System.out.println("=== JDBC Dog Walk Demo (Java 21 · PostgreSQL 17 · HikariCP) ===");
        System.out.println("=== Система выгула собак ===\n");

        try {
            SchemaInitializer.initialize();
            System.out.println("БД готова.\n");
        } catch (SQLException e) {
            System.err.println("Ошибка инициализации: " + e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.print("""
                    [1] CRUD  [2] Запросы  [3] Всё  [0] Выход
                    > """);

            try {
                switch (scanner.nextLine().trim()) {
                    case "1" -> runCrudMenu(scanner);
                    case "2" -> runBusinessMenu(scanner);
                    case "3" -> runAllDemo();
                    case "0" -> running = false;
                    default -> System.out.println("Неверный выбор.");
                }
            } catch (SQLException e) {
                System.err.println("Ошибка SQL: " + e.getMessage());
            }
        }

        System.out.println("До свидания!");
        ConnectionManager.close();
    }

    private static void runCrudMenu(Scanner scanner) throws SQLException {
        while (true) {
            System.out.print("""
                    [1] Create  [2] Read  [3] Update  [4] Delete
                    [5] Batch   [6] Транзакция  [7] Всё  [0] Назад
                    > """);

            switch (scanner.nextLine().trim()) {
                case "1" -> crudDemo.demoCreate();
                case "2" -> crudDemo.demoRead();
                case "3" -> crudDemo.demoUpdate();
                case "4" -> crudDemo.demoDelete();
                case "5" -> crudDemo.demoBatchInsert();
                case "6" -> crudDemo.demoTransaction();
                case "7" -> runAllCrud();
                case "0" -> { return; }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllCrud() throws SQLException {
        crudDemo.demoCreate();
        crudDemo.demoRead();
        crudDemo.demoUpdate();
        crudDemo.demoDelete();
        crudDemo.demoBatchInsert();
        crudDemo.demoTransaction();
    }

    private static void runBusinessMenu(Scanner scanner) throws SQLException {
        while (true) {
            System.out.print("""
                    [1] Выгульщики по ставке (от дешёвых к дорогим)
                    [2] Собаки и их владельцы
                    [3] Полная информация о собаке (ввести номер)
                    [4] 3 последние заявки
                    [5] Активные прогулки (незавершённые)
                    [6] Общая статистика
                    [7] Всё
                    [0] Назад
                    > """);

            switch (scanner.nextLine().trim()) {
                case "1" -> bizQuery.walkersByRate();
                case "2" -> bizQuery.dogsWithOwners();
                case "3" -> {
                    System.out.print("Введите регистрационный номер собаки: ");
                    try {
                        int dogNumber = Integer.parseInt(scanner.nextLine().trim());
                        bizQuery.dogFullHistory(dogNumber);
                    } catch (NumberFormatException e) {
                        System.out.println("Ошибка: введите число");
                    }
                }
                case "4" -> bizQuery.lastThreeApplications();
                case "5" -> bizQuery.activeWalks();
                case "6" -> bizQuery.overallStatistics();
                case "7" -> runAllBusinessQueries();
                case "0" -> { return; }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllBusinessQueries() throws SQLException {
        bizQuery.walkersByRate();
        bizQuery.dogsWithOwners();
        System.out.print("Введите регистрационный номер собаки для полной истории: ");
        Scanner scanner = new Scanner(System.in);
        try {
            int dogNumber = Integer.parseInt(scanner.nextLine().trim());
            bizQuery.dogFullHistory(dogNumber);
        } catch (NumberFormatException e) {
            System.out.println("Пропускаем запрос №3 (неверный ввод)");
        }
        bizQuery.lastThreeApplications();
        bizQuery.activeWalks();
        bizQuery.overallStatistics();
    }

    private static void runAllDemo() throws SQLException {
        System.out.println("\n--- CRUD ---");
        runAllCrud();
        System.out.println("\n--- Бизнес-запросы ---");
        runAllBusinessQueries();
        System.out.println("\nГотово.");
    }
}