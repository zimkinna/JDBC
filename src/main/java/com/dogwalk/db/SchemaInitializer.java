package com.dogwalk.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Collectors;

public class SchemaInitializer {

    private static final Logger log = LoggerFactory.getLogger(SchemaInitializer.class);

    public static void initialize() throws SQLException {
        log.info("Инициализация схемы БД...");

        if (tablesExist()) {
            log.info("Таблицы уже существуют, инициализация пропущена");
            return;
        }

        executeSqlFile("schema.sql");
        seedTestData();
        log.info("Схема БД создана и заполнена тестовыми данными");
    }

    private static boolean tablesExist() throws SQLException {
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) FROM information_schema.tables " +
                            "WHERE table_schema = 's_dog_walk' AND table_name = 'owners'"
            );
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    private static void executeSqlFile(String fileName) throws SQLException {
        String sql;
        try (InputStream is = SchemaInitializer.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) throw new RuntimeException("SQL-файл не найден: " + fileName);
            sql = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения SQL-файла: " + fileName, e);
        }

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("Выполнен SQL-файл: {}", fileName);
        }
    }

    private static void seedTestData() throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                seedOwners(conn);
                seedBreeds(conn);
                seedWalkers(conn);
                seedDogs(conn);
                seedApplications(conn);
                seedUploads(conn);
                conn.commit();
                log.info("Тестовые данные загружены");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static void seedOwners(Connection conn) throws SQLException {
        String sql = "INSERT INTO owners (mail, surname, name, patronymic, phone_number) VALUES (?, ?, ?, ?, ?)";
        Object[][] owners = {
                {"abc@mail.ru", "Иванов", "Иван", "Иванович", "89111111111"},
                {"abcde@mail.ru", "Петров", "Петр", "Петрович", "89222222222"},
                {"def@mail.ru", "Иванова", "Мария", "", "89333333333"},
                {"defji@gmail.com", "Сидорова", "Дарья", "Владимировна", "89444444444"},
                {"hook@yandex.ru", "Гаврилов", "Виктор", "", "89555555555"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] o : owners) {
                ps.setString(1, (String) o[0]);
                ps.setString(2, (String) o[1]);
                ps.setString(3, (String) o[2]);
                ps.setString(4, (String) o[3]);
                ps.setString(5, (String) o[4]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedBreeds(Connection conn) throws SQLException {
        String sql = "INSERT INTO breeds (title, size, wool_length) VALUES (?, ?, ?)";
        Object[][] breeds = {
                {"Йоркширский терьер", "маленькая", "длинная"},
                {"Корги", "средняя", "средняя"},
                {"Такса", "средняя", "короткая"},
                {"Той-терьер", "маленькая", "короткая"},
                {"Лабрадор", "крупная", "средняя"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] b : breeds) {
                ps.setString(1, (String) b[0]);
                ps.setString(2, (String) b[1]);
                ps.setString(3, (String) b[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedWalkers(Connection conn) throws SQLException {
        String sql = "INSERT INTO walkers (work_experience, rate, free_hours) VALUES (?, ?, ?)";
        Object[][] walkers = {
                {"Выгульщик, стаж 3 года", "500.00", "пн-пт 9:00-14:00, сб-вс 10:00-12:00"},
                {"Кинолог, стаж 5 лет", "600.00", "пн-вс 8:00-11:00, 18:00-21:00"},
                {"Студент ветеринарного колледжа, 3 курс", "400.00", "пн-пт 17:00-23:00, сб-вс 7:00-12:00"},
                {"Кинолог, стаж 10 лет", "750.00", "пн-вс 8:00-15:00"},
                {"Ветеринар, стаж 3 года", "450.00", "пн-пт 10:00-17:00"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] w : walkers) {
                ps.setString(1, (String) w[0]);
                ps.setBigDecimal(2, new BigDecimal((String) w[1]));
                ps.setString(3, (String) w[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedDogs(Connection conn) throws SQLException {
        String sql = "INSERT INTO dogs (mail, title, age, characteristics_features, medical_contraindications) " +
                "VALUES (?, ?, ?, ?, ?)";
        Object[][] dogs = {
                {"abc@mail.ru", "Такса", 3, "Добрая, активная, игривая", ""},
                {"abcde@mail.ru", "Той-терьер", 6, "Спокойная, боится детей, осторожная", "Аллергия на говядину"},
                {"def@mail.ru", "Лабрадор", 1, "Энергичная, любопытная", "Аллергия на цветочную пыльцу"},
                {"defji@gmail.com", "Йоркширский терьер", 11, "Ласковая, любит детей, доверчивая", "Ожирение"},
                {"hook@yandex.ru", "Корги", 4, "Умная, хорошо ходит на поводке", ""}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] d : dogs) {
                ps.setString(1, (String) d[0]);
                ps.setString(2, (String) d[1]);
                ps.setShort(3, ((Integer) d[2]).shortValue());
                ps.setString(4, (String) d[3]);
                ps.setString(5, (String) d[4]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedApplications(Connection conn) throws SQLException {
        String sql = "INSERT INTO applications (registration_number, id_walker, application_date, application_time, duration_minutes, cost) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        Object[][] apps = {
                {1, 5, "2026-04-09", "10:00:00", 60, "450.00"},
                {2, 3, "2026-04-09", "18:30:00", 90, "600.00"},
                {3, 1, "2026-04-10", "09:00:00", 90, "750.00"},
                {4, 2, "2026-04-10", "09:00:00", 120, "1200.00"},
                {5, 4, "2026-04-11", "12:30:00", 30, "375.00"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] a : apps) {
                ps.setInt(1, (Integer) a[0]);
                ps.setInt(2, (Integer) a[1]);
                ps.setDate(3, Date.valueOf((String) a[2]));
                ps.setTime(4, Time.valueOf((String) a[3]));
                ps.setInt(5, (Integer) a[4]);
                ps.setBigDecimal(6, new BigDecimal((String) a[5]));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedUploads(Connection conn) throws SQLException {
        String sql = "INSERT INTO uploads (record_number, route_track, text_description, release_status) VALUES (?, ?, ?, ?)";
        Object[][] uploads = {
                {1, "От метро Сокольники до Главной аллеи, вокруг Песочной площадки",
                        "Прогулка по парку, собака активно бегала за мячом, настроение отличное", "завершено"},
                {2, "От Патриарших прудов до Малой Бронной, через Ермолаевский переулок",
                        "Спокойная прогулка, собака хорошо слушалась, без происшествий", "завершено"},
                {3, "От ВДНХ до Останкинского парка, вдоль Каменских прудов",
                        "Долгая прогулка, встретили других собак, всё прошло дружелюбно", "в процессе"},
                {4, "От Парка Горького до Нескучного сада, вдоль набережной",
                        "Утренний выгул, собака спокойна, выполнила все команды", "не начато"},
                {5, "От метро Филевский парк до Береговой улицы, вокруг Мосфильмовского пруда",
                        "Быстрая прогулка перед работой, собака сделала все дела", "завершено"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] u : uploads) {
                ps.setInt(1, (Integer) u[0]);
                ps.setString(2, (String) u[1]);
                ps.setString(3, (String) u[2]);
                ps.setString(4, (String) u[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}