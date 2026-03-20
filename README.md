# Effective Mobile Bank - Backend API

Система управления банковскими картами и транзакциями. REST API сервис для работы с пользователями, картами и переводами.

## Технологический стек

*   **Java 21**
*   **Spring Boot 3.x**
*   **PostgreSQL**
*   **Spring Data JPA** (Hibernate)
*   **Liquibase** (Миграции БД)
*   **Spring Security** + **JWT** (RSA, Access & Refresh tokens)
*   **Junit 5**, **Mockito** (Тесты)
*   **Docker** & **Docker Compose**
*   **OpenAPI / Swagger** (Документация)

## Функциональность

### Роли
*   **USER**: Обычный клиент банка.
*   **ADMIN**: Администратор системы.

### Возможности
*   **Аутентификация**: Регистрация, вход, обновление токена (Refresh Token).
*   **Карты**:
    *   Администратор может создавать карты пользователям.
    *   Просмотр списка карт (с пагинацией и фильтрацией).
    *   Номера карт хранятся в зашифрованном виде (имитация), отдаются маскированными (`**** **** **** 1234`).
    *   Блокировка карт (пользователь — только свои, админ — любые).
*   **Транзакции**:
    *   Переводы между своими картами.
    *   Проверка статусов карт и баланса.
    *   Логирование транзакций в БД.
*   **Управление пользователями**:
    *   Администратор может просматривать список пользователей, блокировать и разблокировать их.
    *   Поиск пользователей по ID.

## Запуск приложения

### Требования
*   Docker и Docker Compose
*   (Опционально) Java 21 и Maven для локальной сборки

### Шаг 1: Генерация ключей для JWT
Перед первым запуском необходимо сгенерировать пару RSA ключей.
Выполните скрипт в корне проекта:

```bash
./gen_keys.sh
```

Это создаст папку `certs` с файлами `private.pem` и `public.pem`.

### Шаг 2: Запуск через Docker Compose

```bash
docker-compose up --build
```

Приложение запустится на порту `8080`.
База данных PostgreSQL будет доступна на порту `5432`.

## Документация API (Swagger)

После запуска приложения, интерактивная документация доступна по адресу:

👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

Здесь вы можете посмотреть все эндпоинты, схемы данных (DTO) и потестировать запросы.

### Основные эндпоинты

#### Auth
*   `POST /api/v1/auth/register` — Регистрация нового пользователя.
*   `POST /api/v1/auth/login` — Вход в систему (получение токенов).
*   `POST /api/v1/auth/refresh` — Обновление Access токена.

#### Cards (Client)
*   `GET /api/v1/my/cards` — Получение своих карт.
*   `POST /api/v1/my/cards/{id}/block-request` — Блокировка своей карты.

#### Cards (Admin)
*   `GET /api/v1/admin/cards` — Получение всех карт (фильтрация).
*   `POST /api/v1/admin/cards` — Выпуск новой карты пользователю.
*   `PATCH /api/v1/admin/cards/{id}/status` — Смена статуса карты.

#### Transactions
*   `POST /api/v1/transactions/transfer` — Перевод средств между своими счетами.

#### Users (Admin)
*   `GET /api/v1/admin/users` — Список всех пользователей.
*   `PATCH /api/v1/admin/users/{id}/block` — Блокировка пользователя.

## Тестирование

Для запуска тестов используйте Maven:

```bash
./mvnw test
```

## Разработка

Для локального запуска (без Docker для приложения, но с Docker для БД):

1.  Поднимите БД:
    ```bash
    docker-compose up db -d
    ```
2.  Настройте переменные окружения в IDE или `application.properties`:
    ```properties
    SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/effective_mobile_bank
    SPRING_DATASOURCE_USERNAME=postgres
    SPRING_DATASOURCE_PASSWORD=password
    AUTH_PRIVATE_KEY_PATH=classpath:certs/private.pem
    AUTH_PUBLIC_KEY_PATH=classpath:certs/public.pem
    ```
    *(Убедитесь, что ключи скопированы в resources/certs или укажите полный путь к файлам на диске)*


