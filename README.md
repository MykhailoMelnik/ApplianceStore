# Appliance Store - Spring Boot Application

Spring Boot веб-додаток для управління магазином побутової техніки з повною реалізацією всіх вимог проекту.

## Технології

- **Spring Boot 3.2.0**
- **Spring Data JPA** - для роботи з базою даних
- **Spring Security** - аутентифікація та авторизація
- **Thymeleaf** - шаблонізатор для Front-End
- **H2 Database** - для тестування (in-memory)
- **PostgreSQL** - для production
- **Lombok** - для спрощення коду
- **ModelMapper** - для маппінгу DTO
- **AOP** - для логування
- **BCrypt** - для хешування паролів

## Структура проекту

```
src/main/java/com/appliancestore/
├── aspect/          # AOP аспекти для логування
├── config/          # Конфігураційні класи
├── controller/      # REST/Web контролери
├── dto/             # Data Transfer Objects
├── entity/          # JPA сутності
├── exception/       # Custom exceptions та exception handlers
├── repository/      # Spring Data JPA репозиторії
├── service/         # Бізнес-логіка
└── validation/      # Custom validators
```

## Вимоги

- Java 17+
- Maven 3.6+

## Налаштування

### Development (H2 in-memory)

За замовчуванням проект використовує H2 in-memory базу даних. Просто запустіть додаток:

```bash
mvn spring-boot:run
```

H2 Console доступна за адресою: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:appliancestore`
- Username: `sa`
- Password: (порожнє)

### Production (PostgreSQL)

#### Варіант 1: Використання Docker (рекомендовано)

1. Запустіть PostgreSQL контейнер:
```bash
docker-compose up -d
```

2. Запустіть додаток з профілем `prod`:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

#### Варіант 2: Локальна установка PostgreSQL

1. Встановіть та запустіть PostgreSQL на вашому сервері

2. Створіть базу даних PostgreSQL:
```sql
CREATE DATABASE appliancestore;
```

3. Налаштуйте підключення в `application.yml` (профіль `prod`):
   - Змініть `username` та `password` на ваші дані
   - Змініть `url` якщо PostgreSQL на іншому хості/порту

4. Запустіть з profile `prod`:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Або через змінні оточення:
```bash
export SPRING_PROFILES_ACTIVE=prod
mvn spring-boot:run
```

**Примітка:** При запуску з профілем `prod`:
- Використовується PostgreSQL замість H2
- H2 Console вимкнено
- Thymeleaf cache увімкнено (для продуктивності)
- SQL скрипти (`schema.sql` та `data.sql`) виконуються автоматично

**Docker команди:**
- Запуск: `docker-compose up -d`
- Зупинка: `docker-compose down`
- Перегляд логів: `docker-compose logs -f postgres`
- Видалення даних: `docker-compose down -v`

## Початкові дані

При старті додатку автоматично створюються:

### Користувачі:
- **admin** / password (ROLE_ADMIN)
- **employee1** / password (ROLE_EMPLOYEE)
- **customer1** / password (ROLE_CUSTOMER)

**Примітка:** Пароль для всіх користувачів: `password` (хешований через BCrypt)

### Категорії:
- Refrigerators
- Washing Machines
- Dishwashers
- Ovens
- Microwaves

### Техніка:
- 5 прикладів техніки в різних категоріях

## Функціональність

### ✅ Реалізовано:

1. **Spring Data JPA**
   - Репозиторії з custom queries
   - Pagination та Sorting

2. **Spring Security**
   - Database-backed Authentication
   - Role-based access control (ADMIN, EMPLOYEE, CUSTOMER)
   - Method-level security (@PreAuthorize)
   - URL-based security
   - Strong password policies (custom validator)
   - CSRF protection (можна увімкнути)
   - Приховані stack traces

3. **DTOs**
   - UserDTO, ApplianceDTO, OrderDTO, CategoryDTO, OrderItemDTO, LoginDTO

4. **SQL Scripts**
   - schema.sql для створення структури БД
   - data.sql для початкових даних

5. **Інтернаціоналізація (i18n)**
   - Англійська (en)
   - Українська (uk)
   - Перемикання через параметр `?lang=en` або `?lang=uk`

6. **Валідація**
   - Валідація в контролерах
   - Валідація в DTO
   - Custom validator для сильних паролів
   - Відображення помилок валідації в формах

7. **Exception Handling**
   - Custom exceptions (ResourceNotFoundException)
   - Global exception handler
   - Error pages

8. **Логування**
   - AOP для логування бізнес-логіки
   - Логування помилок
   - Логування подій безпеки
   - Debug рівень логування

9. **Database Configuration**
   - H2 для тестування (in-memory)
   - PostgreSQL для production

10. **Order Management**
    - Створення замовлень
    - Перегляд замовлень
    - Оновлення статусу замовлень
    - Автоматичне оновлення залишків на складі

11. **Searching, Pagination & Sorting**
    - Пагінація для списків
    - Сортування
    - Пошук (готово до розширення)

## API Endpoints

### Публічні:
- `GET /` - Головна сторінка
- `GET /home` - Головна сторінка
- `GET /appliances` - Список техніки
- `GET /appliances/{id}` - Деталі техніки
- `GET /login` - Сторінка входу
- `GET /register` - Сторінка реєстрації

### Для авторизованих користувачів:
- `GET /orders` - Список замовлень користувача
- `GET /orders/new` - Форма створення замовлення
- `POST /orders` - Створення замовлення

### Для ADMIN/EMPLOYEE:
- `GET /appliances/new` - Форма додавання техніки
- `POST /appliances` - Створення техніки
- `GET /appliances/{id}/edit` - Форма редагування
- `POST /appliances/{id}` - Оновлення техніки
- `POST /appliances/{id}/delete` - Видалення техніки
- `GET /orders/all` - Всі замовлення
- `POST /orders/{id}/status` - Оновлення статусу

## Тестування

Для запуску тестів:
```bash
mvn test
```

**Примітка:** Потрібно додати unit тести для сервісів та контролерів.

## Розробка

### Додавання нової функціональності:

1. Створіть Entity в `entity/`
2. Створіть Repository в `repository/`
3. Створіть DTO в `dto/`
4. Створіть Service в `service/`
5. Створіть Controller в `controller/`
6. Створіть Thymeleaf templates в `resources/templates/`

## Ліцензія

Цей проект створено для навчальних цілей.


