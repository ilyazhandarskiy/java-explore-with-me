> [!IMPORTANT]
> **Для ревьюера:** [Открыть Pull Request](https://github.com/ilyazhandarskiy/java-explore-with-me/pull/4)

# Explore With Me

- [Спецификация OpenAPI основного сервиса](ewm-main-service-spec.json)
- [Спецификация OpenAPI сервиса статистики](ewm-stats-service-spec.json)
- [Схема базы данных основного сервиса](main/src/main/resources/schema.sql)

## Запуск

Понадобятся JDK 21, Maven и Docker с Docker Compose.

В корневом каталоге проекта соберите приложение и запустите сервисы.

```bash
mvn clean package
docker compose up --build
```

Основной сервис будет доступен по адресу `http://localhost:8080`.

## Схема БД основного сервиса

`PK` — первичный ключ, `FK` — внешний ключ, `UK` — уникальный ключ. Все поля обязательны, кроме помеченных `NULL`. На связях указано правило `ON DELETE`.

```mermaid
erDiagram
    users ||..o{ events : "initiator_id CASCADE"
    categories ||..o{ events : "category_id RESTRICT"
    users ||..o{ participation_requests : "requester_id CASCADE"
    events ||..o{ participation_requests : "event_id CASCADE"
    compilations ||--o{ compilation_events : "compilation_id CASCADE"
    events ||--o{ compilation_events : "event_id CASCADE"
    events ||..o{ comments : "event_id CASCADE"
    users ||..o{ comments : "author_id CASCADE"
    comments ||--o{ comment_likes : "comment_id CASCADE"
    users ||--o{ comment_likes : "user_id CASCADE"

    users {
        bigint id PK "IDENTITY"
        varchar(250) name
        varchar(254) email UK
    }

    categories {
        bigint id PK "IDENTITY"
        varchar(50) name UK
    }

    events {
        bigint id PK "IDENTITY"
        varchar(120) title
        varchar(2000) annotation
        varchar(7000) description
        bigint category_id FK
        bigint initiator_id FK
        timestamp event_date
        timestamp created_on "DEFAULT CURRENT_TIMESTAMP"
        timestamp published_on "NULL"
        float8 lat
        float8 lon
        boolean paid "DEFAULT FALSE"
        integer participant_limit "DEFAULT 0, CHECK >= 0"
        boolean request_moderation "DEFAULT TRUE"
        varchar(20) state "DEFAULT PENDING, CHECK"
    }

    participation_requests {
        bigint id PK "IDENTITY"
        bigint event_id FK "UK с requester_id"
        bigint requester_id FK
        timestamp created "DEFAULT CURRENT_TIMESTAMP"
        varchar(20) status "DEFAULT PENDING, CHECK"
    }

    compilations {
        bigint id PK "IDENTITY"
        varchar(50) title UK
        boolean pinned "DEFAULT FALSE"
    }

    compilation_events {
        bigint compilation_id PK, FK
        bigint event_id PK, FK
    }

    comments {
        bigint id PK "IDENTITY"
        bigint version "DEFAULT 0"
        bigint event_id FK
        bigint author_id FK
        varchar(2000) content "CHECK"
        varchar(20) status "DEFAULT PENDING, CHECK"
        varchar(500) rejection_reason "NULL, CHECK"
        timestamp created_on "DEFAULT CURRENT_TIMESTAMP"
        timestamp edited_on "NULL"
        timestamp moderated_on "NULL, CHECK"
    }

    comment_likes {
        bigint comment_id PK, FK
        bigint user_id PK, FK
        timestamp created_on "DEFAULT CURRENT_TIMESTAMP"
    }
```

### Составные ключи

| Таблица | Ограничение |
| --- | --- |
| `participation_requests` | `UNIQUE (event_id, requester_id)` |
| `compilation_events` | `PRIMARY KEY (compilation_id, event_id)` |
| `comment_likes` | `PRIMARY KEY (comment_id, user_id)` |

### Ограничения CHECK

| Поле | Условие |
| --- | --- |
| `events.state` | `PENDING`, `PUBLISHED` или `CANCELED` |
| `events.participant_limit` | `>= 0` |
| `participation_requests.status` | `PENDING`, `CONFIRMED`, `REJECTED` или `CANCELED` |
| `comments.content` | `TRIM(content) <> ''` |
| `comments.status` | `PENDING`, `APPROVED` или `REJECTED` |
| `comments.rejection_reason` | При `REJECTED` обязательно и после `TRIM` не пусто. В остальных статусах — `NULL`. |
| `comments.moderated_on` | При `PENDING` — `NULL`. При `APPROVED` и `REJECTED` — `NOT NULL`. |
