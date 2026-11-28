# Task List: учебный перенос backend со Spring Boot на Quarkus

Создан 26 ноября 2026. Выход на работу 1 декабря 2026.

Этот документ нужен, чтобы:
1. быстро поднять окружение для Quarkus-версии backend;
2. помнить, **зачем** делается перенос и какие задачи осталось выполнить;
3. держать перед глазами контракт API, который нельзя сломать.

---

## 1. Зачем этот переход

Это **учебный** проект. Spring-версия остаётся рабочей, удалять или заменять её не нужно.

| Причина | Пояснение |
|---|---|
| Стек новой команды | Команда пишет на Java 17, Quarkus 3.30, JAX-RS (RESTEasy), Hibernate ORM, Liquibase, Quarkus Scheduler, Dapr и transactional outbox. Тесты на JUnit 5, Mockito и REST Assured. |
| Предметная область уже знакома | Логика задач (CRUD + переключение статуса) уже написана на Spring. Всё внимание уходит на **отличия стека**, а не на придумывание бизнес-логики. |
| Сравнение двух реализаций | Один и тот же API на Spring и на Quarkus. Разница в DI, транзакциях, обработке ошибок и конфигурации видна построчно. |
| Существующий фронт как клиент | React-фронт можно направить на новый backend. Если контракт сохранён, фронт работает без изменений, и это лучший регрессионный тест. |
| Работа с API не только через Swagger UI | curl, `.http`-файлы IntelliJ, REST Assured, сгенерированный TypeScript-клиент (`openapi-typescript`). |

**Что сознательно не входит в учебный проект:** SOAP/CXF, Node/tsoa, Groovy, OpenTelemetry, GKE, Backstage. Их лучше осваивать на реальных задачах в команде.

---

## 2. Где находится исходный проект

- **Путь на машине:** `/home/vert/Desktop/task-list`
- **Git:** `git@github.com:VertiaevBogdan/task-list.git`, основная ветка `master`

### Структура

```
/home/vert/Desktop/task-list
├── backend/                  # Исходный backend: Spring Boot 4.1.2, Java 25 (эталон, не трогать)
│   ├── pom.xml
│   └── src/main/java/com/vert/backend/
│       ├── BackendApplication.java
│       ├── config/           # CorsConfig, CorsProperties (@ConfigurationProperties)
│       ├── controller/       # TaskController (@RestController, /api/tasks)
│       ├── service/          # TaskService
│       ├── repository/       # TaskRepository extends JpaRepository<Task, Long>
│       ├── mapper/           # TaskMapper (статическая утилита)
│       ├── model/entity/     # Task (@Entity, таблица TASKS)
│       └── dto/
│           ├── request/      # TaskRequest, TaskIdsRequest, UpdateStausTaskRequest
│           └── response/     # TaskResponse
│   └── src/main/resources/application.yaml
├── frontend/                 # React 19 + Vite + TypeScript + Tailwind/daisyUI, axios
│   └── src/api/axios.ts      # baseURL: "http://localhost:8080/api"
│   └── src/api/task.ts       # вызовы API
├── docker-compose.yml        # PostgreSQL 16 для Spring-версии (task-db, 5432)
└── backend-quarkus/          # ← НОВЫЙ модуль (создаётся по этому документу)
```

### Как сейчас запускается исходный проект

```bash
cd /home/vert/Desktop/task-list
docker compose up -d                 # PostgreSQL: localhost:5432, БД task-db, postgres/password
cd backend && ./mvnw spring-boot:run # http://localhost:8080
cd ../frontend && npm install && npm run dev   # http://localhost:5173
```

Схема БД в Spring-версии создаётся через `spring.jpa.hibernate.ddl-auto: update`, миграций нет.

---

## 3. Контракт API, который нужно сохранить

Базовый путь: `/api/tasks`. Источник: `backend/src/main/java/com/vert/backend/controller/TaskController.java`.

| # | Метод | Путь | Тело запроса | Ответ в Spring | Использует фронт |
|---|---|---|---|---|---|
| 1 | GET | `/api/tasks` | — | 200, `TaskResponse[]` | да (`getTasks`) |
| 2 | GET | `/api/tasks/{id}` | — | 200, `TaskResponse` или **пустое тело**, если нет ⚠️ | нет |
| 3 | POST | `/api/tasks` | `TaskRequest` | **200**, `TaskResponse` | да (`createTask`) |
| 4 | DELETE | `/api/tasks/{id}` | — | 204 | да (`deleteTask`) |
| 5 | DELETE | `/api/tasks` | `TaskIdsRequest` ⚠️ | 204 | нет |
| 6 | PATCH | `/api/tasks/{id}/status` | — | 200, `TaskResponse` (статус переключается) | да (`switchTaskStatus`) |
| 7 | PATCH | `/api/tasks` | `TaskIdsRequest` | 200, `TaskResponse[]` | нет |
| 8 | PATCH | `/api/tasks/{id}` | `TaskRequest` | 200, `TaskResponse` | да (`editTask`) |

### JSON-модели

```jsonc
// TaskRequest
{ "title": "string", "text": "string" }

// TaskIdsRequest
{ "taskIds": [1, 2, 3] }

// TaskResponse
{ "id": 1, "title": "string", "text": "string", "status": false, "createdAt": "2026-11-26T10:00:00Z" }
```

### Известные особенности контракта (решить осознанно)

- **#2 `Optional` в ответе.** Spring при отсутствии задачи вернёт 200 с пустым телом. В Quarkus нужно вернуть **404**. Это осознанное изменение поведения, и оно совпадает с веткой `fix/task-not-found-exception`.
- **#3 POST отдаёт 200, а не 201.** Для совместимости можно оставить 200. Если перейти на 201, фронт не сломается (axios считает успехом любой 2xx), но это всё равно изменение контракта, и его надо зафиксировать.
- **#5 DELETE с телом.** JAX-RS это допускает, но часть прокси и клиентов отбрасывает тело у DELETE. Оставить ради совместимости и записать как технический долг.
- **Формат `createdAt`.** Проверить, что Jackson в Quarkus сериализует `Instant` так же, как Spring: ISO-8601, а не число.

---

## 4. Подготовка окружения

### 4.1. Что уже есть на машине (проверено 26.11)

| Инструмент | Состояние |
|---|---|
| Java | 25 (`openjdk 25.0.5.1`). **JDK 17 нет** |
| Maven | есть (`/usr/bin/mvn`) |
| Docker | есть (`/usr/bin/docker`). Нужен для Quarkus Dev Services |
| Quarkus CLI | нет. Не обязателен, хватит Maven |

### 4.2. JDK 17 (как в команде)

Минимальный вариант: собирать JDK 25 с `--release 17`. Это задаётся в `pom.xml` (см. 4.4), и компилятор запретит синтаксис и API новее 17.

Рекомендуемый вариант до 1 декабря: установить JDK 17, например через SDKMAN:

```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk list java | grep tem        # найти Temurin 17
sdk install java 17.0.x-tem     # подставить версию из списка
sdk use java 17.0.x-tem         # только в текущем терминале
java -version
```

Не забудь переключить SDK проекта в IntelliJ: `File → Project Structure → SDK`.

**Что из Java 21+ не скомпилируется в 17:** pattern matching в `switch` (`case Task t ->`), record patterns, `SequencedCollection` (`list.getFirst()`), virtual threads. В 17 доступны records, text blocks, `instanceof` с переменной (`if (o instanceof Task t)`) и sealed classes.

### 4.3. Генерация проекта

Вариант 1, через браузер: https://code.quarkus.io
- Group: `com.vert`, Artifact: `backend-quarkus`, Build tool: Maven, Java: 17, версия Quarkus **3.30.x**
- Расширения: `rest-jackson`, `hibernate-orm`, `jdbc-postgresql`, `hibernate-validator`, `smallrye-openapi`, `liquibase`
- Скачать архив и распаковать в `/home/vert/Desktop/task-list/backend-quarkus`

Вариант 2, через Maven (точную patch-версию 3.30.x посмотри на code.quarkus.io):

```bash
cd /home/vert/Desktop/task-list
mvn io.quarkus.platform:quarkus-maven-plugin:3.30.0:create \
  -DprojectGroupId=com.vert \
  -DprojectArtifactId=backend-quarkus \
  -DjavaVersion=17 \
  -Dextensions="rest-jackson,hibernate-orm,jdbc-postgresql,hibernate-validator,smallrye-openapi,liquibase" \
  -DnoCode
```

JUnit 5 и REST Assured добавятся в тестовые зависимости автоматически.

Позже, на Дне 4, добавить планировщик:

```bash
cd backend-quarkus && ./mvnw quarkus:add-extension -Dextensions="scheduler"
```

### 4.4. `pom.xml`: проверить Java 17

В `<properties>` должно быть:

```xml
<maven.compiler.release>17</maven.compiler.release>
```

### 4.5. `src/main/resources/application.properties` (стартовая версия, День 1)

```properties
# HTTP: 8081, чтобы не конфликтовать со Spring на 8080
quarkus.http.port=8081

# CORS для фронта (аналог CorsConfig/CorsProperties из Spring)
quarkus.http.cors.enabled=true
quarkus.http.cors.origins=http://localhost:5173,http://localhost:5174

# БД: в dev и test НЕ указываем URL, тогда Quarkus Dev Services сам поднимет PostgreSQL в Docker
quarkus.datasource.db-kind=postgresql

# День 1: схему создаёт Hibernate. С Дня 2 заменить на Liquibase (см. раздел 6)
quarkus.hibernate-orm.schema-management.strategy=drop-and-create
quarkus.hibernate-orm.log.sql=true

# OpenAPI / Swagger UI
quarkus.smallrye-openapi.path=/q/openapi
quarkus.swagger-ui.always-include=true
```

> ⚠️ **Не подключай Quarkus к БД `task-db` из `docker-compose.yml` со стратегией `drop-and-create`**: она удалит таблицу Spring-версии. Для обучения используй Dev Services (отдельный временный контейнер). Если нужна постоянная БД, создай отдельную, например `task-db-quarkus`, и задай её только в профиле `%prod`:
> ```properties
> %prod.quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/task-db-quarkus
> %prod.quarkus.datasource.username=postgres
> %prod.quarkus.datasource.password=password
> ```
> Пароли в реальных проектах передаются через переменные окружения, а не коммитятся.

> Примечание: в старых версиях Quarkus свойство называлось `quarkus.hibernate-orm.database.generation`. Если IDE подсвечивает новое имя как неизвестное, проверь документацию своей версии.

### 4.6. Запуск

```bash
cd /home/vert/Desktop/task-list/backend-quarkus
./mvnw quarkus:dev
```

| URL | Что там |
|---|---|
| http://localhost:8081/api/tasks | API |
| http://localhost:8081/q/dev-ui | Dev UI: расширения, конфиг, контейнер БД (Dev Services) |
| http://localhost:8081/q/swagger-ui | Swagger UI |
| http://localhost:8081/q/openapi | OpenAPI-спецификация (YAML) |

Полезное в dev-режиме: live reload (код подхватывается при следующем запросе), `r` в консоли запускает тесты, `h` показывает справку.

### 4.7. Направить фронт на Quarkus

В `frontend/src/api/axios.ts` временно поменять `baseURL` на `http://localhost:8081/api`. Лучше вынести его в переменную окружения Vite (`import.meta.env.VITE_API_URL`), но это отдельная задача.

---

## 5. Шпаргалка Spring → Quarkus

| Spring | Quarkus / Jakarta | Комментарий |
|---|---|---|
| `@RestController` + `@RequestMapping("api/tasks")` | `@Path("/api/tasks")` + `@Produces/@Consumes(MediaType.APPLICATION_JSON)` | В JAX-RS контроллер называется «resource» |
| `@GetMapping`, `@PostMapping`, `@PatchMapping`, `@DeleteMapping` | `@GET`, `@POST`, `@PATCH`, `@DELETE` (+ `@Path("/{id}")`) | |
| `@PathVariable Long id` | `@PathParam("id") Long id` | В RESTEasy Reactive имя можно не указывать |
| `@RequestBody TaskRequest r` | просто параметр `TaskRequest r` | Параметр без аннотации считается телом |
| `@ResponseStatus(NO_CONTENT)` | `void`-метод → 204 автоматически, или `Response.noContent()` | |
| `ResponseEntity` | `jakarta.ws.rs.core.Response` или `RestResponse<T>` | |
| `@Service`, `@Component` | `@ApplicationScoped` | CDI-бин |
| `@Autowired` / конструктор | `@Inject` / конструктор | Конструкторная инъекция работает |
| `JpaRepository<Task, Long>` | свой класс с `EntityManager` или `PanacheRepository<Task>` | Уточнить в команде, используют ли Panache |
| `@Transactional` (Spring) | `jakarta.transaction.Transactional` | Другой пакет! |
| `@ControllerAdvice` + `@ExceptionHandler` | `ExceptionMapper<T>` / `@ServerExceptionMapper` | |
| `application.yaml` | `application.properties` | Профили: `%dev.`, `%test.`, `%prod.` |
| `@ConfigurationProperties` | `@ConfigMapping(prefix = "app")` | |
| `@SpringBootTest` + MockMvc | `@QuarkusTest` + REST Assured | |
| `@MockBean` | `@InjectMock` (quarkus-junit5-mockito) | |
| `@Scheduled` (Spring) | `io.quarkus.scheduler.Scheduled` | |
| `ddl-auto: update` | Liquibase | |

---

## 6. План задач по дням

Каждый день заканчивается **критериями готовности**: если они выполнены, день закрыт.

### День 1 (26.11): каркас и первые endpoint'ы

**Задачи**
- [ ] Сгенерировать `backend-quarkus/` (раздел 4.3), выставить Java 17 (4.4), настроить `application.properties` (4.5).
- [ ] Запустить `./mvnw quarkus:dev`, открыть Dev UI и найти там контейнер PostgreSQL от Dev Services.
- [ ] Перенести `Task` (entity), DTO и `TaskMapper`.
- [ ] Написать `TaskRepository` на `EntityManager`: `findAll` (JPQL `SELECT t FROM Task t`), `findById`, `persist`.
- [ ] Написать `TaskService` (`@ApplicationScoped`, `@Transactional` на изменяющих методах).
- [ ] Написать `TaskResource`: endpoint'ы #1, #2, #3.

**Критерии готовности**
- `curl -i localhost:8081/api/tasks` → `200`, `[]`
- `curl -i -X POST localhost:8081/api/tasks -H 'Content-Type: application/json' -d '{"title":"t1","text":"hello"}'` → `200`, JSON с `id`
- `curl -i localhost:8081/api/tasks/999` → **`404`**
- `createdAt` в ответе в формате ISO-8601

**Вопросы для самопроверки**
- Почему сервис должен быть CDI-бином, а не создаваться через `new` в ресурсе?
- Где проходит граница транзакции и почему не в ресурсе?

### День 2 (27.11): Liquibase и тесты

**Задачи**
- [ ] Отключить генерацию схемы Hibernate и включить Liquibase:
  ```properties
  quarkus.hibernate-orm.schema-management.strategy=none
  quarkus.liquibase.migrate-at-start=true
  # по умолчанию changelog: src/main/resources/db/changeLog.xml
  ```
- [ ] Changeset 1: таблица `tasks` (колонки как в `Task`). Учесть, что PostgreSQL приводит имена без кавычек к нижнему регистру, поэтому `TASKS` превратится в `tasks`.
- [ ] Changeset 2: добавить колонку `due_date` (nullable) и поле в `Task`/DTO.
- [ ] Перенести endpoint'ы #4–#8.
- [ ] `@QuarkusTest` + REST Assured: позитивные сценарии и 404 для каждого endpoint'а с `{id}`.
- [ ] Unit-тест `TaskService` с Mockito (по образцу `backend/src/test/.../TaskServiceTest.java`).

**Критерии готовности**
- Приложение стартует, таблица `databasechangelog` содержит 2 changeset'а.
- `./mvnw test` зелёный.
- Фронт (с `baseURL` на 8081) создаёт, редактирует, переключает и удаляет задачи.

**Запомнить:** применённый changeset **нельзя редактировать**. Liquibase хранит его checksum, и при изменении приложение не стартует. Любое изменение схемы оформляется новым changeset'ом.

### День 3 (28.11): ошибки, валидация, работа с API без Swagger UI

**Задачи**
- [ ] Единый формат ошибки, например `{ "status": 404, "message": "Task 999 not found" }`, через `ExceptionMapper` / `@ServerExceptionMapper`.
- [ ] Bean Validation на `TaskRequest`: `@NotBlank text`, `@Size(max = 100) title`, `@Valid` в ресурсе. Для невалидного запроса ожидается 400.
- [ ] Файл `backend-quarkus/http/tasks.http` с запросами на все 8 endpoint'ов (IntelliJ HTTP Client), переменная `{{host}}` в `http-client.env.json`.
- [ ] Сгенерировать TS-типы из спецификации:
  ```bash
  cd frontend
  npx openapi-typescript http://localhost:8081/q/openapi -o src/api/schema.d.ts
  ```
  и попробовать `openapi-typescript-fetch` вместо axios хотя бы для одного вызова.
- [ ] Аннотации OpenAPI (`@Operation`, `@APIResponse`), чтобы в спецификации были описаны коды 404 и 400.

**Критерии готовности**
- Все ошибки API возвращаются в одном JSON-формате.
- Все endpoint'ы можно проверить из `.http`-файла без браузера.
- В `schema.d.ts` есть типы `TaskRequest` и `TaskResponse`.

**Запомнить:** TypeScript-типы, сгенерированные из OpenAPI, **не валидируют** ответ во время выполнения. Они описывают ожидания, а не гарантии.

### День 4 (29.11): Scheduler и transactional outbox

**Задачи**
- [ ] Добавить расширение `scheduler`.
- [ ] Job раз в минуту находит задачи с `due_date < now()` и `status = false` и помечает их просроченными (новое поле или статус, через миграцию Liquibase).
- [ ] Таблица `outbox_event` (миграция): `id`, `aggregate_id`, `event_type`, `payload` (JSON), `created_at`, `published_at`.
- [ ] В `TaskService` при создании, изменении и удалении задачи писать событие в `outbox_event` **в той же транзакции**.
- [ ] Job-публикатор: берёт неопубликованные события, «публикует» их (пока в лог) и проставляет `published_at`.

**Критерии готовности**
- Если бросить исключение после записи задачи, в БД нет ни задачи, ни события (атомарность).
- Каждое событие публикуется, и при рестарте приложения ничего не теряется.

**Вопросы для самопроверки**
- Почему нельзя просто отправить событие в брокер прямо в `createTask`? Что будет, если брокер недоступен или транзакция откатилась после отправки?
- Outbox даёт гарантию «at-least-once». Что это значит для получателя события?

### День 5 (30.11): доводка, по желанию Dapr

**Задачи**
- [ ] Lombok на DTO. Понять, почему `@Data` на JPA-сущности опасен (`equals/hashCode`, ленивые связи, `toString`).
- [ ] `Dockerfile` на `eclipse-temurin:17-jre` (Quarkus генерирует примеры в `src/main/docker/`).
- [ ] По желанию: Dapr локально (`dapr init`, `dapr run`). Публикатор outbox отправляет событие в pub/sub, а отдельный endpoint подписан и логирует его.
- [ ] Записать в этот документ, что получилось, что нет и какие вопросы задать команде.

**Критерии готовности**
- `./mvnw package` собирает jar, образ запускается и отвечает на `/api/tasks`.

---

## 7. Частые проблемы

| Симптом | Вероятная причина | Что сделать |
|---|---|---|
| `Dev Services ... Docker not available` | Docker не запущен или нет прав | `docker ps`. Если нет прав, добавить пользователя в группу `docker` |
| `Port 8081 already in use` | Другой процесс занял порт | `ss -ltnp \| grep 8081` или сменить `quarkus.http.port` |
| Фронт получает CORS error | Origin фронта не в `quarkus.http.cors.origins` | Проверить точный origin (порт 5173 или 5174) |
| `Unrecognized field` / 400 при POST | DTO без конструктора по умолчанию или без сеттеров для Jackson | Добавить no-args-конструктор или использовать record |
| `ContextNotActiveException` / `TransactionRequiredException` | Запись в БД вне `@Transactional` | Повесить `@Transactional` на метод сервиса |
| `@Transactional` «не работает» | Импортирован `org.springframework...` или метод `private` | Использовать `jakarta.transaction.Transactional`, метод должен быть public и вызываться извне бина |
| Liquibase: `checksum validation failed` | Изменён уже применённый changeset | Вернуть changeset как был, а изменение оформить новым |
| Ошибка компиляции на синтаксисе Java 21+ | `release=17` | Переписать на синтаксис Java 17 |

---

## 8. Чек-лист быстрого старта (если вернулся к проекту позже)

```bash
cd /home/vert/Desktop/task-list
git status                                  # не потерять незакоммиченное
docker ps                                   # Docker запущен?
java -version                               # 17 (или 25 с release=17)
cd backend-quarkus && ./mvnw quarkus:dev    # http://localhost:8081
# в другом терминале
cd /home/vert/Desktop/task-list/frontend && npm run dev   # baseURL → 8081
```

Затем открыть раздел 6 и продолжить с первой невыполненной задачи.

---

## 9. Вопросы, которые стоит задать команде в первые дни

- Используется ли Panache или чистый Hibernate ORM с `EntityManager`?
- RESTEasy Reactive или Classic? (От этого зависят `@ServerExceptionMapper` и `RestResponse`.)
- Формат changelog'ов Liquibase (XML/YAML/SQL) и соглашения по именованию changeset'ов.
- Как устроен outbox: кто публикует события (scheduler или отдельный процесс), как обрабатываются повторы?
- Где H2 используется в тестах, а где Testcontainers / Dev Services?
- Принят ли единый формат ошибок API?
