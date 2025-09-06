# Cloud Storage Service

REST-сервис для облачного хранилища файлов с авторизацией и управлением файлами.

## Технологии

- Java 17
- Spring Boot 3.2.0
- PostgreSQL
- JWT для аутентификации
- Maven
- Docker & Docker Compose

## Запуск приложения

### Требования
- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- Node.js 19.7.0+ (для FRONT)

### Запуск BACKEND

1. Клонируйте репозиторий
2. Соберите приложение: `mvn clean package`
3. Запустите контейнеры: `docker-compose up -d`

### Запуск FRONT

1. Установите зависимости: `npm install`
2. Настройте URL бэкенда в `.env`: `VUE_APP_BASE_URL=http://localhost:8080`
3. Запустите фронтенд: `npm run serve`

## API Endpoints

- `POST /login` - Авторизация
- `POST /logout` - Выход
- `GET /list` - Список файлов
- `POST /file` - Загрузка файла
- `DELETE /file` - Удаление файла
- `GET /file` - Скачивание файла

## Тестирование

Запуск unit-тестов: `mvn test`
Запуск интеграционных тестов: `mvn verify`