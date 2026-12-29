# Витрина интернет-магазина

Краткое описание проекта: реактивное веб-приложение на базе **Spring WebFlux** с неблокирующим доступом к базе данных PostgreSQL и серверным рендерингом страниц через Thymeleaf.

---

## Технологический стек

* **Язык и платформа:** Java 17+ / Spring Boot
* **Веб-фреймворк:** Spring WebFlux (реактивный стек на базе Project Reactor)
* **Шаблонизатор:** Thymeleaf (реактивный рендеринг HTML-страниц)
* **Работа с БД (Reactive):**
    * Spring Data R2DBC
    * R2DBC PostgreSQL Driver
    * Hibernate Reactive & Jakarta Persistence API
* **Валидация:** Spring Boot Starter Validation (Bean Validation)
* **Утилиты и маппинг:**
    * Lombok (генерация бойлерплейт-кода)
    * MapStruct (маппинг DTO и сущностей)
* **Тестирование:**
    * JUnit 5 & Spring Boot Test
    * Reactor Test (`StepVerifier`)
    * R2DBC H2 (in-memory база данных для интеграционных тестов)

---

## Требования для запуска

Перед запуском убедитесь, что у вас установлены:
* **JDK** версии 17 или выше
* **PostgreSQL** (версии 13+)
* **Gradle** (или используйте встроенный `./gradlew`)

---

## Настройка и запуск

### 1. Клонирование репозитория

```
git clone <url-вашего-репозитория>
cd <папка-проекта>
```

### 2. Настройка базы данных

Создайте базу данных в PostgreSQL и укажите параметры подключения в файле src/main/resources/application.yml (или application.properties):

```
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/your_database_name
    username: your_username
    password: your_password
```

### 3. Сборка и запуск приложения

```
./gradlew clean build
./gradlew bootRun
```
После запуска приложение будет доступно по адресу: http://localhost:8080

--- 

## Запуск тестов

Для тестирования используется реактивный подход (StepVerifier) и встроенная база данных H2 (r2dbc:h2), поэтому поднимать отдельный инстанс PostgreSQL для тестов не требуется.

```
./gradlew test
```

---

## Эндпоинты (Роуты и Контроллеры)

### Orders

- `GET /orders` — получение списка всех заказов (возвращает HTML-страницу orders.html)
- `GET /orders/{id}` — просмотр деталей заказа (возвращает HTML-страницу order.html)

### Items

- `GET /items?search=search&sort=sort&pageNumber=pageNumber&pageSize=pageSize` - поиск товаров (возвращает HTML-страницу items.html)
- `POST /items/{id}?search=search&sort=sort&pageNumber=pageNumber&pageSize=pageSize&action=action` - изменение количества товаров в корзине со страницы заказов (возвращает редирект на страницу items.html)
- `GET /items/{id}` - получение информации о товаре (возвращает HTML-страницу item.html)

### Cart

- `GET /cart/items` - получение корзины с товарами для определенной сессии (возвращает HTML-страницу cart.html)
- `POST /cart/items?id=id&action=action` - изменение количества товаров в корзине (возвращает HTML-страницу cart.html)
- `POST /buy` - покупка товаров и их удаление из корзины (возвращает редирект на страницу orders.html)

