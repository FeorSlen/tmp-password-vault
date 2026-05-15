# password-vault

Менеджер паролей, REST API. Scala 3, http4s, Doobie, PostgreSQL.

## Запуск

```bash
cp .env.example .env
docker compose up --build
```

Сервер на `http://localhost:8080`, документация на `http://localhost:8080/docs`.  Ну или там где в env написано.

Фильтры для GET `/passwords`: `?name=...&login=...&password=...&comment=...` — любые, любой порядок, нечёткий поиск.

## Как работает история паролей

Таблица не хранит только актуальный пароль — хранит всё. Поле `is_active` отделяет живые записи от архива.

Когда меняется `passwordName` или `login` через PUT, или создаётся новую запись с уже существующим сочетанием `passwordName + login` — старая запись переходит в `is_active = false` и остаётся в истории. DELETE удаляет запись совсем.

`GET /passwords/history` — что было раньше.

## CSV импорт при старте

Если в `.env` задан `CSV_IMPORT_PATH` — при старте приложения данные из файла загрузятся в базу. Невалидная строка роняет старт с ошибкой.

Формат (заголовок обязателен, comment необязателен):
```
passwordName,login,password,comment
github,dev@example.com,secret123,work account
gmail,dev@example.com,pass456,
```

Пример файла — `import.csv` в корне проекта.

## Стек

- http4s + Ember — HTTP сервер
- Doobie — SQL, динамические WHERE через `whereAndOpt`
- Circe — JSON
- Flyway — миграции
- pureconfig — конфиг из env переменных
- PostgreSQL 16, Docker
