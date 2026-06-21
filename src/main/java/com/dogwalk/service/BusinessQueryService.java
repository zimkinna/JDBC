package com.dogwalk.service;

import com.dogwalk.db.ConnectionManager;

import java.sql.*;

public class BusinessQueryService {

    public void walkersByRate() throws SQLException {
        System.out.println("Выгульщики от самого бюджетного до самого дорогого");
        String sql = """
            SELECT 
                w.id_walker AS "ID",
                w.work_experience AS "Опыт работы",
                w.rate AS "Ставка (₽/час)",
                w.free_hours AS "Свободное время",
                COUNT(a.record_number) AS "Количество заявок"
            FROM walkers w
            LEFT JOIN applications a ON w.id_walker = a.id_walker
            GROUP BY w.id_walker, w.work_experience, w.rate, w.free_hours
            ORDER BY w.rate ASC
            """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-6s %-45s %-15s %-35s %-15s%n",
                    "ID", "Опыт работы", "Ставка (₽/час)", "Свободное время", "Кол-во заявок");
            System.out.println("=".repeat(120));
            while (rs.next()) {
                System.out.printf("%-6d %-45s %-15.2f %-35s %-15d%n",
                        rs.getInt("ID"),
                        rs.getString("Опыт работы"),
                        rs.getBigDecimal("Ставка (₽/час)"),
                        rs.getString("Свободное время"),
                        rs.getInt("Количество заявок"));
            }
        }
        System.out.println();
    }

    public void dogsWithOwners() throws SQLException {
        System.out.println("Собаки и их владельцы");
        String sql = """
                SELECT 
                    d.registration_number AS "Рег. номер",
                    b.title AS "Порода",
                    d.age AS "Возраст",
                    b.size AS "Размер",
                    b.wool_length AS "Шерсть",
                    o.surname AS "Фамилия",
                    o.name AS "Имя",
                    o.patronymic AS "Отчество",
                    o.phone_number AS "Телефон",
                    o.mail AS "Email"
                FROM dogs d
                JOIN breeds b ON d.title = b.title
                JOIN owners o ON d.mail = o.mail
                ORDER BY o.surname, b.title
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-6s %-20s %-6s %-10s %-10s %-15s %-10s %-10s %-15s %-25s%n",
                    "№", "Порода", "Возраст", "Размер", "Шерсть",
                    "Фамилия", "Имя", "Отчество", "Телефон", "Email");
            System.out.println("=".repeat(140));
            while (rs.next()) {
                String patronymic = rs.getString("Отчество");
                if (patronymic == null || patronymic.isEmpty()) patronymic = "-";
                System.out.printf("%-6d %-20s %-6d %-10s %-10s %-15s %-10s %-10s %-15s %-25s%n",
                        rs.getInt("Рег. номер"),
                        rs.getString("Порода"),
                        rs.getInt("Возраст"),
                        rs.getString("Размер"),
                        rs.getString("Шерсть"),
                        rs.getString("Фамилия"),
                        rs.getString("Имя"),
                        patronymic,
                        rs.getString("Телефон"),
                        rs.getString("Email"));
            }
        }
        System.out.println();
    }

    public void dogFullHistory(int dogRegistrationNumber) throws SQLException {
        System.out.println("Полная информация о собаке №" + dogRegistrationNumber);

        String dogSql = """
                SELECT 
                    d.registration_number AS "Рег. номер",
                    b.title AS "Порода",
                    d.age AS "Возраст",
                    b.size AS "Размер",
                    b.wool_length AS "Шерсть",
                    d.characteristics_features AS "Особенности характера",
                    d.medical_contraindications AS "Медицинские противопоказания",
                    o.surname AS "Фамилия",
                    o.name AS "Имя",
                    o.patronymic AS "Отчество",
                    o.phone_number AS "Телефон",
                    o.mail AS "Email"
                FROM dogs d
                JOIN breeds b ON d.title = b.title
                JOIN owners o ON d.mail = o.mail
                WHERE d.registration_number = ?
                """;

        String walksSql = """
                SELECT 
                    a.record_number AS "№ заявки",
                    w.work_experience AS "Выгульщик",
                    a.application_date AS "Дата",
                    a.application_time AS "Время",
                    a.duration_minutes AS "Длительность (мин)",
                    a.cost AS "Стоимость (₽)",
                    u.route_track AS "Маршрут",
                    u.text_description AS "Описание",
                    u.release_status AS "Статус"
                FROM applications a
                JOIN walkers w ON a.id_walker = w.id_walker
                LEFT JOIN uploads u ON a.record_number = u.record_number
                WHERE a.registration_number = ?
                ORDER BY a.application_date DESC, a.application_time DESC
                """;

        try (Connection conn = ConnectionManager.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(dogSql)) {
                ps.setInt(1, dogRegistrationNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("\nИНФОРМАЦИЯ О СОБАКЕ");
                        System.out.printf("Регистрационный номер: %d%n", rs.getInt("Рег. номер"));
                        System.out.printf("Порода: %s%n", rs.getString("Порода"));
                        System.out.printf("Возраст: %d лет%n", rs.getInt("Возраст"));
                        System.out.printf("Размер: %s%n", rs.getString("Размер"));
                        System.out.printf("Длина шерсти: %s%n", rs.getString("Шерсть"));
                        System.out.printf("Особенности характера: %s%n",
                                rs.getString("Особенности характера") == null || rs.getString("Особенности характера").isEmpty()
                                        ? "Не указаны" : rs.getString("Особенности характера"));
                        System.out.printf("Медицинские противопоказания: %s%n",
                                rs.getString("Медицинские противопоказания") == null || rs.getString("Медицинские противопоказания").isEmpty()
                                        ? "Отсутствуют" : rs.getString("Медицинские противопоказания"));
                        System.out.println("\nИНФОРМАЦИЯ О ВЛАДЕЛЬЦЕ");
                        String patronymic = rs.getString("Отчество");
                        if (patronymic == null || patronymic.isEmpty()) patronymic = "-";
                        System.out.printf("ФИО: %s %s %s%n",
                                rs.getString("Фамилия"),
                                rs.getString("Имя"),
                                patronymic);
                        System.out.printf("Телефон: %s%n", rs.getString("Телефон"));
                        System.out.printf("Email: %s%n", rs.getString("Email"));
                    } else {
                        System.out.println("Собака с номером " + dogRegistrationNumber + " не найдена");
                        return;
                    }
                }
            }

            System.out.println("\nИСТОРИЯ ПРОГУЛОК");
            try (PreparedStatement ps = conn.prepareStatement(walksSql)) {
                ps.setInt(1, dogRegistrationNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    boolean hasWalks = false;
                    System.out.printf("%-8s %-35s %-12s %-8s %-15s %-12s %-30s %-25s %-15s%n",
                            "№", "Выгульщик", "Дата", "Время", "Длительность", "Стоимость",
                            "Маршрут", "Описание", "Статус");
                    System.out.println("=".repeat(170));
                    while (rs.next()) {
                        hasWalks = true;
                        String route = rs.getString("Маршрут");
                        if (route == null) route = "Нет данных";
                        String description = rs.getString("Описание");
                        if (description == null) description = "Нет данных";
                        System.out.printf("%-8d %-35s %-12s %-8s %-15d %-12.2f %-30s %-25s %-15s%n",
                                rs.getInt("№ заявки"),
                                rs.getString("Выгульщик"),
                                rs.getDate("Дата"),
                                rs.getTime("Время"),
                                rs.getInt("Длительность (мин)"),
                                rs.getBigDecimal("Стоимость (₽)"),
                                route.length() > 28 ? route.substring(0, 27) + "…" : route,
                                description.length() > 23 ? description.substring(0, 22) + "…" : description,
                                rs.getString("Статус") == null ? "Нет отчёта" : rs.getString("Статус"));
                    }
                    if (!hasWalks) {
                        System.out.println("История прогулок отсутствует");
                    }
                }
            }
        }
        System.out.println();
    }

    public void lastThreeApplications() throws SQLException {
        System.out.println("3 последние заявки");
        String sql = """
                SELECT 
                    a.record_number AS "№",
                    b.title AS "Порода",
                    o.surname AS "Фамилия",
                    o.name AS "Имя",
                    w.work_experience AS "Выгульщик",
                    a.application_date AS "Дата",
                    a.application_time AS "Время",
                    a.duration_minutes AS "Мин.",
                    a.cost AS "Стоимость (₽)",
                    u.release_status AS "Статус"
                FROM applications a
                JOIN dogs d ON a.registration_number = d.registration_number
                JOIN breeds b ON d.title = b.title
                JOIN owners o ON d.mail = o.mail
                JOIN walkers w ON a.id_walker = w.id_walker
                LEFT JOIN uploads u ON a.record_number = u.record_number
                ORDER BY a.application_date DESC, a.application_time DESC
                LIMIT 3
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-6s %-20s %-15s %-10s %-30s %-12s %-8s %-8s %-12s %-12s%n",
                    "№", "Порода", "Фамилия", "Имя", "Выгульщик", "Дата", "Время", "Мин.",
                    "Стоимость", "Статус");
            System.out.println("=".repeat(150));
            int count = 0;
            while (rs.next()) {
                count++;
                System.out.printf("%-6d %-20s %-15s %-10s %-30s %-12s %-8s %-8d %-12.2f %-12s%n",
                        rs.getInt("№"),
                        rs.getString("Порода"),
                        rs.getString("Фамилия"),
                        rs.getString("Имя"),
                        rs.getString("Выгульщик"),
                        rs.getDate("Дата"),
                        rs.getTime("Время"),
                        rs.getInt("Мин."),
                        rs.getBigDecimal("Стоимость (₽)"),
                        rs.getString("Статус") == null ? "Нет отчёта" : rs.getString("Статус"));
            }
            if (count == 0) {
                System.out.println("Заявок пока нет");
            }
        }
        System.out.println();
    }

    public void activeWalks() throws SQLException {
        System.out.println("Активные прогулки (незавершенные)");
        String sql = """
                SELECT 
                    u.upload_id AS "ID отчёта",
                    a.record_number AS "№ заявки",
                    b.title AS "Порода",
                    o.surname AS "Владелец",
                    w.work_experience AS "Выгульщик",
                    a.application_date AS "Дата",
                    a.application_time AS "Время",
                    a.duration_minutes AS "Мин.",
                    u.release_status AS "Статус",
                    u.route_track AS "Маршрут",
                    u.text_description AS "Описание"
                FROM uploads u
                JOIN applications a ON u.record_number = a.record_number
                JOIN dogs d ON a.registration_number = d.registration_number
                JOIN breeds b ON d.title = b.title
                JOIN owners o ON d.mail = o.mail
                JOIN walkers w ON a.id_walker = w.id_walker
                WHERE u.release_status IN ('не начато', 'в процессе')
                ORDER BY a.application_date, a.application_time
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-8s %-8s %-20s %-15s %-30s %-12s %-8s %-8s %-12s %-25s %-20s%n",
                    "ID отчёта", "№ заявки", "Порода", "Владелец", "Выгульщик",
                    "Дата", "Время", "Мин.", "Статус", "Маршрут", "Описание");
            System.out.println("=".repeat(170));
            boolean hasActive = false;
            while (rs.next()) {
                hasActive = true;
                String route = rs.getString("Маршрут");
                if (route == null || route.isEmpty()) route = "Не указан";
                String description = rs.getString("Описание");
                if (description == null || description.isEmpty()) description = "Не указано";
                System.out.printf("%-8d %-8d %-20s %-15s %-30s %-12s %-8s %-8d %-12s %-25s %-20s%n",
                        rs.getInt("ID отчёта"),
                        rs.getInt("№ заявки"),
                        rs.getString("Порода"),
                        rs.getString("Владелец"),
                        rs.getString("Выгульщик"),
                        rs.getDate("Дата"),
                        rs.getTime("Время"),
                        rs.getInt("Мин."),
                        rs.getString("Статус"),
                        route.length() > 23 ? route.substring(0, 22) + "…" : route,
                        description.length() > 18 ? description.substring(0, 17) + "…" : description);
            }
            if (!hasActive) {
                System.out.println("Активных прогулок нет");
            }
        }
        System.out.println();
    }

    public void overallStatistics() throws SQLException {
        System.out.println("Общая статистика системы");
        String sql = """
                SELECT 
                    (SELECT COUNT(*) FROM dogs) AS "Всего собак",
                    (SELECT COUNT(*) FROM owners) AS "Всего владельцев",
                    (SELECT COUNT(*) FROM walkers) AS "Всего выгульщиков",
                    (SELECT COUNT(*) FROM applications) AS "Всего заявок",
                    (SELECT COUNT(*) FROM uploads) AS "Всего отчётов",
                    (SELECT COUNT(*) FROM uploads WHERE release_status = 'не начато') AS "Не начато",
                    (SELECT COUNT(*) FROM uploads WHERE release_status = 'в процессе') AS "В процессе",
                    (SELECT COUNT(*) FROM uploads WHERE release_status = 'завершено') AS "Завершено",
                    (SELECT ROUND(SUM(cost), 2) FROM applications) AS "Общая выручка"
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            rs.next();
            System.out.printf("Всего собак: %d%n", rs.getInt("Всего собак"));
            System.out.printf("Всего владельцев: %d%n", rs.getInt("Всего владельцев"));
            System.out.printf("Всего выгульщиков: %d%n", rs.getInt("Всего выгульщиков"));
            System.out.printf("Всего заявок: %d%n", rs.getInt("Всего заявок"));
            System.out.printf("Всего отчётов: %d%n", rs.getInt("Всего отчётов"));
            System.out.printf("Общая выручка: %.2f ₽%n", rs.getBigDecimal("Общая выручка"));
            System.out.println("\nСТАТУСЫ ПРОГУЛОК");
            System.out.printf("Не начато: %d%n", rs.getInt("Не начато"));
            System.out.printf("В процессе: %d%n", rs.getInt("В процессе"));
            System.out.printf("Завершено: %d%n", rs.getInt("Завершено"));
        }
        System.out.println();
    }
}