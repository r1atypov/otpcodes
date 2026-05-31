# OTP Service

Сервис для генерации, отправки и проверки одноразовых OTP-кодов (2FA) с поддержкой ролей пользователей и нескольких каналов доставки.

## Стек

- Java 17
- PostgreSQL 17
- JDBC
- com.sun.net.httpserver
- JWT (jjwt)
- Angus Mail (SMTP)
- jSMPP (SMPP/SMS)
- Telegram Bot API
- SLF4J + Logback

## Функциональность

- Регистрация пользователей с ролями `ADMIN` и `USER`
- Авторизация по логину/паролю, выдача JWT-токена
- Администратор:
  - просмотр и изменение конфигурации OTP (длина кода, TTL)
  - просмотр списка пользователей (кроме админов)
  - удаление пользователей (с каскадным удалением их OTP-кодов)
- Пользователь:
  - генерация OTP для операции
  - отправка OTP через Email, SMS, Telegram или запись в файл
  - валидация OTP-кода
- Планировщик, помечающий просроченные коды как `EXPIRED`

## Структура БД

Основные таблицы:

- `users` — пользователи (логин, хеш пароля, роль)
- `otp_config` — конфигурация OTP (одна строка)
- `otp_codes` — OTP-коды (код, статус, время жизни, пользователь, операция)

SQL-скрипты создания таблиц см. в файле `sql/schema.sql` (или в документации проекта).

## Конфигурация

Файл `src/main/resources/application.properties`:

```properties
db.url=jdbc:postgresql://localhost:5432/otpdb
db.user=otp_user
db.password=otp_password

jwt.secret=very_secret_key_change_me
jwt.ttl.seconds=3600

server.port=8080
