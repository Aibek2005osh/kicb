# User Phone App

Веб-приложение на **Spring Boot MVC + PostgreSQL + Thymeleaf**.  
Управление пользователями и их номерами телефонов с полным CRUD функционалом.

---

## О проекте

Приложение работает с двумя таблицами — **User** (Пользователь) и **Phone** (Телефон).  
Один пользователь может иметь несколько номеров телефонов (связь One-to-Many).  
Реализованы операции добавления, просмотра, редактирования и удаления данных.

---

## Технологии

- Java
- Spring Boot
- Spring Data JPA + Hibernate
- Thymeleaf
- PostgreSQL
- Lombok
- JUnit 5 + Mockito

---

## Структура проекта

```
src/
├── main/
│   ├── java/com/example/userphoneapp/
│   │   ├── controller/
│   │   │   ├── UserController.java        # HTTP маршруты для пользователей
│   │   │   └── PhoneController.java       # HTTP маршруты для телефонов
│   │   ├── entity/
│   │   │   ├── User.java                  # Модель таблицы users
│   │   │   └── Phone.java                 # Модель таблицы phones
│   │   ├── repository/
│   │   │   ├── UserRepository.java        # Операции с БД для пользователей
│   │   │   └── PhoneRepository.java       # Операции с БД для телефонов
│   │   ├── service/
│   │   │   ├── UserService.java           # Интерфейс сервиса пользователей
│   │   │   ├── PhoneService.java          # Интерфейс сервиса телефонов
│   │   │   └── impl/
│   │   │       ├── UserServiceImpl.java   # Бизнес-логика пользователей
│   │   │       └── PhoneServiceImpl.java  # Бизнес-логика телефонов
│   │   ├── dto/
│   │   │   ├── request/
│   │   │   │   ├── UserRequest.java       # Данные формы + валидация
│   │   │   │   └── PhoneRequest.java      # Данные формы + валидация
│   │   │   └── response/
│   │   │       ├── UserResponse.java      # Объект ответа пользователя
│   │   │       └── PhoneResponse.java     # Объект ответа телефона
│   │   ├── exception/
│   │   │   └── ResourceNotFoundException.java  # Исключение при отсутствии ресурса
│   │   └── UserPhoneAppApplication.java   # Главный класс
│   └── resources/
│       ├── templates/
│       │   ├── index.html                 # Главная страница
│       │   ├── users/
│       │   │   ├── list.html              # Список пользователей
│       │   │   └── form.html              # Форма добавления/редактирования
│       │   └── phones/
│       │       ├── list.html              # Список телефонов
│       │       └── form.html              # Форма добавления/редактирования
│       ├── static/css/style.css           # Стили интерфейса
│       └── application.properties         # Конфигурация приложения
└── test/
    └── java/com/example/userphoneapp/
        ├── service/
        │   ├── UserServiceTest.java        # Unit тесты (8 тестов)
        │   └── PhoneServiceTest.java       # Unit тесты (6 тестов)
        └── UserphoneappApplicationTests.java  # Тест контекста Spring
```

---

## Архитектура

Приложение построено по паттерну **MVC (Model-View-Controller)**:

```
Браузер → Controller → Service → Repository → PostgreSQL
               ↓
          Thymeleaf (HTML)
```

| Слой | Классы | Назначение |
|------|--------|------------|
| Controller | UserController, PhoneController | Принимает HTTP запросы |
| Service | UserServiceImpl, PhoneServiceImpl | Бизнес-логика |
| Repository | UserRepository, PhoneRepository | Работа с базой данных |
| Entity | User, Phone | Модели таблиц |
| DTO | UserRequest/Response, PhoneRequest/Response | Передача данных |

---

## База данных

### Таблица users
```sql
CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    date_of_birth DATE
);
```

### Таблица phones
```sql
CREATE TABLE phones (
    id           BIGSERIAL PRIMARY KEY,
    phone_number VARCHAR(20) NOT NULL,
    user_id      BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE
);
```

Связь **One-to-Many**: один пользователь — много телефонов.  
При удалении пользователя его телефоны удаляются автоматически (CASCADE).

---

## URL маршруты

### Пользователи (/users)
| URL | Метод | Действие |
|-----|-------|----------|
| `/users` | GET | Список всех пользователей |
| `/users/new` | GET | Форма добавления |
| `/users` | POST | Сохранение нового пользователя |
| `/users/{id}/edit` | GET | Форма редактирования |
| `/users/{id}/edit` | POST | Сохранение изменений |
| `/users/{id}/delete` | POST | Удаление пользователя |

### Телефоны (/phones)
| URL | Метод | Действие |
|-----|-------|----------|
| `/phones` | GET | Список всех телефонов |
| `/phones/new` | GET | Форма добавления |
| `/phones/new?userId=X` | GET | Добавить телефон конкретному пользователю |
| `/phones` | POST | Сохранение нового телефона |
| `/phones/{id}/edit` | GET | Форма редактирования |
| `/phones/{id}/edit` | POST | Сохранение изменений |
| `/phones/{id}/delete` | POST | Удаление телефона |

---

## Валидация

Валидация работает на двух уровнях: **client-side** (JavaScript) и **server-side** (@Valid).

| Поле | Правило |
|------|---------|
| name | Обязательное, 2-100 символов |
| email | Обязательное, формат email, уникальное |
| dateOfBirth | Необязательное, дата в прошлом |
| phoneNumber | Обязательное, 7-15 цифр, уникальное |
| userId | Обязательное, ID существующего пользователя |

---

## Тесты

В проекте **15 unit-тестов** на JUnit 5 + Mockito.

### UserServiceTest (8 тестов)
| Тест | Что проверяет |
|------|---------------|
| findAll_ShouldReturnAllUsers | Возвращает список всех пользователей |
| findAll_WhenEmpty_ShouldReturnEmptyList | Корректно обрабатывает пустой список |
| findById_WithValidId_ShouldReturnUser | Находит пользователя по ID |
| findById_WithInvalidId_ShouldThrowException | Выбрасывает исключение при неверном ID |
| create_WithValidRequest_ShouldCreateUser | Создаёт нового пользователя |
| create_WithDuplicateEmail_ShouldThrowException | Отклоняет дублирующийся email |
| delete_WithValidId_ShouldDeleteUser | Удаляет пользователя |
| delete_WithNonExistentId_ShouldThrowException | Выбрасывает исключение при отсутствующем ID |

### PhoneServiceTest (6 тестов)
| Тест | Что проверяет |
|------|---------------|
| findAll_ShouldReturnAllPhones | Возвращает список всех телефонов |
| create_WithValidRequest_ShouldCreatePhone | Добавляет новый телефон |
| create_WithNonExistentUser_ShouldThrowException | Отклоняет добавление к несуществующему пользователю |
| create_WithDuplicateNumber_ShouldThrowException | Отклоняет дублирующийся номер |
| delete_WithValidId_ShouldDeletePhone | Удаляет телефон |
| findByUserId_ShouldReturnUserPhones | Возвращает телефоны конкретного пользователя |

### Запуск тестов
```powershell
$env:JAVA_HOME = "C:\Users\NoutSpace\.jdks\openjdk-23.0.2"
.\mvnw test
```

Результат:
```
Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## Запуск приложения

**1. Создать базу данных:**
```sql
CREATE DATABASE userphonedb;
```

**2. Настроить `application.properties`:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/userphonedb
spring.datasource.username=postgres
spring.datasource.password=ваш_пароль
```

**3. Запустить в IntelliJ IDEA:**  
Открыть `UserPhoneAppApplication.java` → нажать **Run**.

**4. Открыть в браузере:**  
`http://localhost:8080`

> Таблицы создаются автоматически при первом запуске.