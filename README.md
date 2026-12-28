# Менеджер задач

[![build](https://github.com/Albion14/java-project-99/actions/workflows/build.yml/badge.svg)](https://github.com/Albion14/java-project-99/actions/workflows/build.yml)

[![hexlet-check](https://github.com/Albion14/java-project-99/actions/workflows/hexlet-check.yml/badge.svg)](https://github.com/Albion14/java-project-99/actions/workflows/hexlet-check.yml)

[![JaCoCo coverage](https://img.shields.io/badge/JaCoCo-91.91%25-brightgreen)](https://github.com/Albion14/java-project-99/actions/workflows/build.yml)

Менеджер задач — веб-приложение для управления задачами. Пользователи могут создавать и редактировать задачи, назначать исполнителей, выбирать статусы и метки. Приложение предоставляет REST API с JWT-аутентификацией и документацией Swagger/OpenAPI.

[Открыть приложение на Render](https://java-project-99-0nfi.onrender.com/) · [Swagger UI](https://java-project-99-0nfi.onrender.com/swagger-ui.html)

## Стек

Java 21, Spring Boot, Spring Data JPA, Spring Security, JWT, PostgreSQL, H2, React Admin, OpenAPI, Sentry, Gradle.

## Локальный запуск

Понадобятся JDK 21, Node.js с npm и Git. Gradle запускается через wrapper.

```bash
git clone https://github.com/Albion14/java-project-99.git
cd java-project-99
npm ci
npx build-frontend
./gradlew bootRun
```

В Windows используйте `.\gradlew.bat bootRun` вместо `./gradlew bootRun`.
Откройте http://localhost:8080/. Профиль `dev` использует H2 в памяти.
При первом запуске создаётся учебный пользователь `hexlet@example.com` с паролем `qwerty`.

## API

Описание доступно по адресу http://localhost:8080/swagger-ui.html.
Получите JWT запросом `POST /api/login` с полями `username` и `password`.
Для остальных API-запросов передавайте заголовок `Authorization: Bearer <token>`.

Ресурсы находятся по путям `/api/users`, `/api/tasks`, `/api/task_statuses` и `/api/labels`.
Список задач поддерживает параметры `titleCont`, `assigneeId`, `status` и `labelId`.

## Проверки

```bash
./gradlew build
```

Сборка запускает JUnit, Spotless и проверку JaCoCo с порогом покрытия инструкций 80%.
HTML-отчёт находится в `build/reports/jacoco/test/html`.
Также доступны команды `make lint`, `make test` и `make build`.

## Production

Dockerfile собирает интерфейс и приложение. Для запуска с профилем `prod` задайте переменные окружения

| Переменная | Назначение |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | JDBC URL PostgreSQL |
| `DB_USERNAME` | Пользователь PostgreSQL |
| `DB_PASSWORD` | Пароль PostgreSQL |
| `JWT_SECRET` | Случайный секрет для подписи JWT, минимум 32 байта |
| `SENTRY_DSN` | DSN проекта Sentry для отправки ошибок |

Render передаёт порт через `PORT`. Секреты храните в настройках окружения сервиса.
После первого запуска смените пароль учебного администратора в production.

---

<details>
<summary>Автоматические тесты Хекслета</summary>

Тесты запускаются на каждый коммит. За запуск отвечает файл `.github/workflows/hexlet-check.yml` — не удаляйте и не переименовывайте ни его, ни репозиторий.

</details>

## О Хекслете

[Хекслет](https://ru.hexlet.io/) — школа программирования: авторские программы обучения с практикой, поддержкой наставников и реальными проектами, которые остаются в резюме. Этот репозиторий — один из таких проектов.
