# Explore With Me

Сервис для поиска событий и совместного досуга. Пользователи создают события, находят интересные мероприятия и подают заявки на участие.

## Возможности

| Кто | Что может делать |
| --- | --- |
| Посетитель | Смотреть категории и подборки, искать опубликованные события по тексту, дате, категории, платности и наличию мест. Сортировать результаты по дате или просмотрам. |
| Пользователь | Создавать и редактировать свои события, устанавливать лимит участников, подтверждать и отклонять заявки. Подавать и отменять собственные заявки. |
| Администратор | Управлять пользователями, категориями и подборками, редактировать события, публиковать их или отклонять. |

## Сервисы и запуск

Проект использует Java 21, Spring Boot, Spring Data JPA и PostgreSQL. Сервисы обмениваются данными по HTTP и хранят их в отдельных базах.

- [Основной API](ewm-main-service-spec.json) (`main`, порт `8080`) обслуживает события, заявки, категории, подборки и пользователей.
- [API статистики](ewm-stats-service-spec.json) (`stats`, порт `9090`) записывает обращения через `POST /hit`. Метод `GET /stats` возвращает число обращений за период с фильтром по URI и возможностью учитывать только уникальные IP-адреса.

Для запуска нужны JDK 21, Maven и Docker Compose. Из корня проекта выполните

```bash
mvn clean package
docker compose up --build
```

## Схемы баз данных

### Основной сервис · `ewmdb`

[SQL-схема](main/src/main/resources/schema.sql) описывает шесть таблиц. У каждого события один инициатор и одна категория. Событие может входить в несколько подборок.

```mermaid
erDiagram
    users ||--o{ events : "создаёт"
    categories ||--o{ events : "объединяет"
    users ||--o{ participation_requests : "подаёт"
    events ||--o{ participation_requests : "принимает"
    compilations ||--o{ compilation_events : "содержит"
    events ||--o{ compilation_events : "входит в подборки"

    users {
        bigint id PK
        varchar(250) name
        varchar(254) email UK
    }

    categories {
        bigint id PK
        varchar(50) name UK
    }

    events {
        bigint id PK
        varchar(120) title
        varchar(2000) annotation
        varchar(7000) description
        bigint category_id FK
        bigint initiator_id FK
        timestamp event_date
        timestamp created_on
        timestamp published_on "может быть NULL"
        float8 lat
        float8 lon
        boolean paid
        int participant_limit
        boolean request_moderation
        varchar(20) state
    }

    participation_requests {
        bigint id PK
        bigint event_id FK
        bigint requester_id FK
        timestamp created
        varchar(20) status
    }

    compilations {
        bigint id PK
        varchar(50) title UK
        boolean pinned
    }

    compilation_events {
        bigint compilation_id PK, FK
        bigint event_id PK, FK
    }
```

В `participation_requests` пара `(event_id, requester_id)` уникальна. Один пользователь может подать только одну заявку на конкретное событие. В `compilation_events` пара `(compilation_id, event_id)` образует составной первичный ключ.

### Сервис статистики · `statsdb`

[SQL-схема](stats/stats-server/src/main/resources/schema.sql) содержит одну таблицу. Каждая запись хранит имя приложения, URI запроса, IP-адрес клиента и время обращения.

```mermaid
erDiagram
    stats {
        bigint id PK
        varchar(255) app
        varchar(255) uri
        varchar(255) ip
        timestamp timestamp
    }
```
