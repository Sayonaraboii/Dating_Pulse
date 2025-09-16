[README.md](https://github.com/user-attachments/files/22364637/README.md)
# Pulse — Dating MVP (аналог Pure) на Java / Spring Boot

## 📌 Описание

**Pulse** — это минимально жизнеспособный аналог приложения Pure, написанный на **Java 17 + Spring Boot 3**.  
Приложение реализует анонимные быстрые знакомства «здесь и сейчас» с упором на **эфемерность**:  
профили и сообщения автоматически удаляются по истечении времени жизни (TTL).

### Основные возможности:
- 🔑 Анонимная регистрация по email/телефону с одноразовым кодом (OTP).
- ⏳ Эфемерные профили: живут 24 часа, потом очищаются.
- 📍 Поиск людей рядом по гео-радиусу и времени последней активности.
- 💘 Взаимный лайк создаёт **Match**, доступный для чата.
- 💬 Реалтайм-чат (WebSocket STOMP) c авто-удалением сообщений через 12 ч.
- 🖼 Загрузка фото (локально в `uploads/`).
- 🛡 JWT-аутентификация и stateless-безопасность.
- 🗑 Планировщик (cron) для очистки старых профилей и сообщений.

---

## 🏗 Технологии

- **Java 17**
- **Spring Boot 3.x**
    - Web / Validation
    - Spring Data JPA (PostgreSQL)
    - Spring Security (JWT, custom filter)
    - WebSocket (STOMP + SockJS)
    - Scheduling
- **PostgreSQL 16** (через Docker Compose)
- **Maven**
- **JUnit 5 + Mockito** (тесты)

---

## 📂 Структура проекта

pulse/
├─ backend/
│ ├─ pom.xml
│ └─ src/
│ ├─ main/java/com/pulse/app/
│ │ ├─ org.example.PulseApplication.java
│ │ ├─ config/ # Конфигурация (Security, WebSocket, JWT, Jackson, Cleanup)
│ │ ├─ controller/ # REST + WS контроллеры
│ │ ├─ dto/ # DTO для API
│ │ ├─ entity/ # JPA сущности
│ │ ├─ repo/ # Репозитории
│ │ ├─ service/ # Бизнес-логика
│ │ └─ util/ # Утилиты (например, GeoUtil)
│ └─ main/resources/
│ ├─ application.yml
│ └─ schema.sql
├─ docker/
│ └─ docker-compose.yml # PostgreSQL
└─ README.md
