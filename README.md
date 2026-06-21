# JDBC Dog Walk Demo — Демонстрация JDBC + PostgreSQL

Консольное приложение на Java 21 + JDBC + PostgreSQL, демонстрирующее работу с реляционной БД на примере системы выгула собак.

## Требования

- Java 21 JDK
- Maven 3.9+
- PostgreSQL 17 (локально или Docker)

### Быстрый запуск PostgreSQL через Docker

docker run -d --name postgres-dogwalk \
-e POSTGRES_PASSWORD=postgres \
-p 5432:5432 \
postgres:17

Создайте базу данных:
docker exec -it postgres-dogwalk psql -U postgres -c "CREATE DATABASE dog_walk;"

## Как запустить

1. Настройте подключение в src/main/resources/application.properties:
   db.url=jdbc:postgresql://localhost:5432/dog_walk
   db.username=postgres
   db.password=postgres

2. Запустите:
   mvn clean compile exec:java

Приложение автоматически создаст таблицы и заполнит тестовыми данными.

## Структура проекта

jdbc-dogwalk-demo/
├── pom.xml                              # Maven: PostgreSQL, HikariCP, SLF4J
├── src/main/
│   ├── java/com/dogwalk/
│   │   ├── Main.java                    # Точка входа + интерактивное меню
│   │   ├── db/
│   │   │   ├── ConnectionManager.java   # HikariCP connection pool
│   │   │   └── SchemaInitializer.java   # DDL + тестовые данные
│   │   ├── model/                       # POJO-модели (6 классов)
│   │   ├── dao/                         # DAO — CRUD (6 классов)
│   │   └── service/
│   │       ├── CrudDemoService.java     # Демо CRUD-операций
│   │       └── BusinessQueryService.java # 6 бизнес-запросов
│   └── resources/
│       ├── application.properties       # Конфигурация БД
│       ├── logback.xml                  # Логирование
│       └── schema.sql                   # DDL-скрипт
└── README.md

## Схема БД (6 таблиц)

| Таблица | PK | Описание |
|---------|-----|----------|
| Владелец | mail (VARCHAR) | Владелец собаки |
| Порода | title (VARCHAR) | Порода собаки |
| Выгульщик | id_walker (SERIAL) | Выгульщик собак |
| Собака | registration_number (SERIAL) | Собака (владелец + порода + возраст) |
| Заявка | record_number (SERIAL) | Заявка на выгул (собака + выгульщик + время + стоимость) |
| Отчёт | upload_id (SERIAL) | Отчёт о прогулке (заявка + маршрут + статус) |

## Демонстрируемые техники JDBC

| Техника | Где | Описание |
|---------|-----|----------|
| PreparedStatement | Все DAO | Параметризованные запросы (защита от SQL-injection) |
| Statement.RETURN_GENERATED_KEYS | DAO insert | Получение сгенерированных ключей |
| Batch Insert | DogDao.batchInsert() | Массовая вставка через addBatch/executeBatch |
| Транзакции | ApplicationDao.createApplicationWithCheck() | setAutoCommit(false) + commit/rollback |
| Connection Pool | ConnectionManager | HikariCP — пул соединений |
| ResultSet → POJO | Все DAO | Маппинг результатов в объекты |
| TIMESTAMPTZ | UploadDao | Работа с временными зонами |
| Text blocks | BusinessQueryService | Java 21 многострочные строки |
| Pattern matching switch | Модели | switch expressions |

## 6 Бизнес-запросов

| # | Запрос | SQL-техники |
|---|--------|-------------|
| 1 | Выгульщики по ставке | ORDER BY ASC |
| 2 | Собаки и владельцы | JOIN (3 таблицы) |
| 3 | Полная история собаки | JOIN (6 таблиц), параметризованный |
| 4 | 3 последние заявки | ORDER BY DESC, LIMIT |
| 5 | Активные прогулки | LEFT JOIN, IN, фильтрация |
| 6 | Общая статистика | COUNT, SUM, подзапросы |

## Зависимости

| Пакет | Версия | Назначение |
|-------|--------|------------|
| postgresql | 42.7.5 | PostgreSQL JDBC Driver |
| HikariCP | 6.2.1 | Connection Pool |
| slf4j-api | 2.0.16 | Logging API |
| logback-classic | 1.5.15 | Logging Implementation |