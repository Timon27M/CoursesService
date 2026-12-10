# CoursesService — учебная платформа (Spring Boot + PostgreSQL)

REST-сервис учебной платформы: пользователи, курсы, модули, уроки, задания,
решения, тесты (Quiz), отзывы. Реализованы JPA-модель (15 сущностей),
бизнес-логика, REST API, JWT-аутентификация, интеграционные тесты.

---

## 1. Про `.env` файл

В корень репозитория **специально закоммичен файл `.env`** с данными для подключения
к PostgreSQL (URL, логин, пароль, имя БД). Это сделано, чтобы проверяющему **не
приходилось вручную создавать** `.env` и подставлять свои значения — достаточно
склонировать репозиторий и выполнить шаги ниже.

> В реальном проекте `.env` в git не попадает (он в `.gitignore`). Здесь —
> осознанное исключение для удобства проверки.

---

## 2. Запуск проекта

### 2.1. Клонирование

```bash
git clone https://github.com/Timon27M/CoursesService.git
cd CoursesService
```
2.2. Запуск PostgreSQL через Docker

PostgreSQL разворачивается через docker-compose, файл лежит в
courses_service_infra/docker-compose.yml. Данные для подключения берутся из
.env (см. раздел 1).

Что нужно:

    Установить и запустить Docker Desktop (или Docker Engine с плагином
    docker-compose). Без запущенного Docker контейнер с БД не поднимется.

    Поднять контейнер с PostgreSQL. В pom.xml уже настроен плагин
    exec-maven-plugin (execution id docker-postgres), который сам заходит в
    папку courses_service_infra, подхватывает --env-file ../.env и выполняет
    docker-compose up -d --build. Запуск одной командой из корня проекта:
    bash

    ./mvnw exec:exec@docker-postgres

    Эквивалентная команда «вручную» (если не хотите через Maven):

    cd courses_service_infra
    docker-compose --env-file ../.env up -d --build
    cd ..

    После выполнения в Docker появится контейнер с PostgreSQL, база данных
    создастся автоматически (имя БД, логин, пароль — из .env).

    Проверить, что контейнер поднялся:

    docker ps

    В списке должен быть контейнер с PostgreSQL (например,
    courses_service_infra-postgres-1) в статусе Up.

2.3. Запуск приложения

Убедившись, что контейнер с PostgreSQL запущен, запустите Spring Boot
приложение из корня проекта:

```bash
./mvnw spring-boot:run
```

Либо через IDE — запустить класс
com.example.CoursesService.CoursesServiceApplication.

После старта приложение доступно на http://localhost:8095. Схема БД
создаётся/обновляется автоматически (spring.jpa.hibernate.ddl-auto=update).

    Если PostgreSQL ещё не поднят, приложение упадёт на старте с ошибкой
    подключения к БД — сначала выполните шаг 2.2.

---

---

## 3. Наполнение БД тестовыми данными (DataInitializer)

В проекте есть `DataInitializer`
(`configurations/DataInitializer.java`), который при старте приложения создаёт
тестовые данные: преподавателя, двух студентов, категорию, теги, курс со
структурой (модули → уроки → задания), тест с вопросами и вариантами ответов,
записи студентов на курс, сдачу задания, прохождение теста и отзыв.

### Как запустить наполнение

Ничего отдельно запускать не нужно — инициализатор **включён по умолчанию** и
срабатывает автоматически при старте приложения (шаг 2.3). Достаточно, чтобы в
`application.yaml` было:

```yaml
app:
  init-data:
    enabled: true
    teacher-email: teacher@example.com
    teacher-password: teacher123
    student1-email: student1@example.com
    student2-email: student2@example.com
    student-password: student123
```

После запуска приложения в логах появятся строки вида:

```
DataInitializer: start
DataInitializer: created user teacher@example.com (TEACHER)
DataInitializer: created user student1@example.com (STUDENT)
DataInitializer: created user student2@example.com (STUDENT)
...
DataInitializer: done. Course id=..., teacher=..., student1=..., student2=...
```
Это означает, что тестовые данные успешно записаны в БД.
Повторный запуск

DataInitializer идемпотентен: перед созданием каждой сущности он ищет её
по естественному ключу (email для пользователей, название для категорий/тегов/
модулей/уроков и т.д.). Поэтому повторный запуск приложения не создаёт
дублей — в логах будут только start и done, без created ....
Как отключить наполнение

Если нужна «чистая» БД (без тестовых данных), выставьте в application.yaml:

```yaml
app:
  init-data:
    enabled: false
```

или переопределите переменной окружения при запуске:

```bash
APP_INIT_DATA_ENABLED=false ./mvnw spring-boot:run
```

Готовые учётные записи после наполнения

```
Email	               Пароль	        Роль
teacher@example.com	teacher123	TEACHER
student1@example.com	student123	STUDENT
student2@example.com	student123	STUDENT
```

Эти учётки можно использовать для входа (раздел 4) и проверки защищённых
эндпоинтов.

---

## 4. Аутентификация и авторизация (Spring Security + JWT)

В проекте настроен **Spring Security с JWT**. Все эндпоинты, кроме `/auth/**`,
`/swagger-ui/**` и `/v3/api-docs/**`, **требуют** заголовок:

Authorization: Bearer <JWT>
text


Без токена защищённые эндпоинты вернут `401 Unauthorized`, а при недостатке
прав (например, STUDENT пытается создать курс) — `403 Forbidden`.

### Как получить токен

Перед обращением к защищённым эндпоинтам нужно **зарегистрироваться** или
**войти** — и получить JWT.

**Вариант 1 — регистрация нового пользователя:**
```
POST /auth/register
Content-Type: application/json

{
"email": "myuser@example.com",
"password": "password123"
}
```

**Вариант 2 — вход под существующим пользователем.** Можно взять готовые
учётки, созданные `DataInitializer` (см. раздел 3), — они задаются в
`application.yaml`:

```yaml
app:
  init-data:
    enabled: true
    teacher-email: teacher@example.com
    teacher-password: teacher123
    student1-email: student1@example.com
    student2-email: student2@example.com
    student-password: student123
```
```
POST /auth/login
Content-Type: application/json

{
  "email": "teacher@example.com",
  "password": "teacher123"
}
```
В ответ на /auth/register или /auth/login придёт JSON:

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9...." }
```

Как использовать токен

Скопируйте значение token и передавайте его в заголовке Authorization при
каждом запросе к защищённым эндпоинтам:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9....
```

После этого становятся доступны защищённые эндпоинты — в пределах прав роли
пользователя:

    STUDENT — запись на курсы, сдача заданий, прохождение тестов, отзывы;

    TEACHER — управление своими курсами (модули, уроки, задания, тесты),
    проверка решений и результатов;

    ADMIN — полный доступ, включая управление чужими курсами, категориями и
    тегами.

    В Swagger UI токен удобно вставлять через кнопку Authorize (см. раздел 5):
    туда нужно вставить токен без префикса Bearer — springdoc добавит его
    сам.


markdown

---

## 5. REST API, Swagger и перечень эндпоинтов

### 5.1. Swagger UI

В проект добавлен **springdoc-openapi**:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.2.1</version>
</dependency>
```
После запуска приложения Swagger UI доступен по адресу:

http://localhost:8095/swagger-ui/index.html

(альтернативный путь — http://localhost:8095/swagger-ui.html, происходит
редирект на актуальный UI).

Как пользоваться:

    Получите токен через POST /auth/login (раздел 4) прямо в Swagger.

    Нажмите кнопку Authorize (замочек в правом верхнем углу).

    Вставьте токен без префикса Bearer (springdoc добавит его сам).

    Нажмите Authorize → Close. Теперь все запросы из Swagger идут с JWT.

5.2. Перечень эндпоинтов

Обозначения доступа:

    все — без аутентификации (только /auth/**);

    аутентиф. — любой вошедший пользователь;

    STUDENT / TEACHER / ADMIN — только с указанной ролью;

    владелец/ADMIN — преподаватель-владелец курса, к которому относится
    ресурс, либо ADMIN;

    сам/ADMIN — сам пользователь (id из JWT совпадает с путём) либо ADMIN.

```
1. POST /auth/register — регистрация пользователя

   Регистрирует нового пользователя, создавая запись в БД (роль STUDENT по умолчанию).

   На вход: { "email": String, "password": String }

   На выход: { "token": String }

   Доступ: все

2. POST /auth/login — авторизация пользователя

   Проверяет email и пароль, возвращает JWT-токен для доступа к защищённым эндпоинтам.

   На вход: { "email": String, "password": String }

   На выход: { "token": String }

   Доступ: все

3. POST /profile/add — создание/обновление профиля

   Создаёт или обновляет профиль текущего пользователя (био и аватар).

   Требует Authorization: Bearer <token>.

   На вход: { "bio": String, "avatarUrl": String }

   На выход: DefaultSuccessResponse

   Доступ: аутентиф.

4. POST /categories — создание категории

   Создаёт новую категорию курсов.

   На вход: { "name": String }

   На выход: CategoryResponse

   Доступ: TEACHER/ADMIN

5. GET /categories — список категорий

   Возвращает все категории.

   На вход: -

   На выход: List<CategoryResponse>

   Доступ: аутентиф.

6. GET /categories/{id} — категория по id

   Возвращает категорию по её идентификатору.

   На вход: - (path: id)

   На выход: CategoryResponse

   Доступ: аутентиф.

7. PUT /categories/{id} — переименование категории

   Меняет название категории.

   На вход: { "name": String } (path: id)

   На выход: CategoryResponse

   Доступ: TEACHER/ADMIN

8. DELETE /categories/{id} — удаление категории

   Удаляет категорию; запрещено, если в ней есть курсы.

   На вход: - (path: id)

   На выход: DefaultSuccessResponse

   Доступ: TEACHER/ADMIN

9. POST /tags — создание тега

   Создаёт новый тег.

   На вход: { "name": String }

   На выход: TagResponse

   Доступ: TEACHER/ADMIN

10. GET /tags — список тегов

    Возвращает все теги.

    На вход: -

    На выход: List<TagResponse>

    Доступ: аутентиф.

11. GET /tags/{id} — тег по id

    Возвращает тег по идентификатору.

    На вход: - (path: id)

    На выход: TagResponse

    Доступ: аутентиф.

12. PUT /tags/{id} — переименование тега

    Меняет название тега.

    На вход: { "name": String } (path: id)

    На выход: TagResponse

    Доступ: TEACHER/ADMIN

13. DELETE /tags/{id} — удаление тега

    Удаляет тег (убирается и из курсов).

    На вход: - (path: id)

    На выход: DefaultSuccessResponse

    Доступ: TEACHER/ADMIN

14. POST /courses — создание курса

    Создаёт курс; преподаватель = текущий пользователь.

    На вход: { "title": String, "description": String, "categoryId": UUID, "tagNames": Set<String> }

    На выход: CourseShortResponse

    Доступ: TEACHER/ADMIN

15. GET /courses — список курсов

    Возвращает все курсы (краткие карточки).

    На вход: -

    На выход: List<CourseShortResponse>

    Доступ: аутентиф.

16. GET /courses/{id} — курс по id

    Возвращает краткую карточку курса.

    На вход: - (path: id)

    На выход: CourseShortResponse

    Доступ: аутентиф.

17. GET /courses/{id}/structure — структура курса

    Возвращает полную структуру курса (модули + уроки) через JOIN FETCH.

    На вход: - (path: id)

    На выход: CourseStructureResponse

    Доступ: аутентиф.

18. GET /courses/by-category/{categoryId} — курсы категории

    Возвращает курсы указанной категории.

    На вход: - (path: categoryId)

    На выход: List<CourseShortResponse>

    Доступ: аутентиф.

19. GET /courses/by-teacher/{teacherId} — курсы преподавателя

    Возвращает курсы указанного преподавателя.

    На вход: - (path: teacherId)

    На выход: List<CourseShortResponse>

    Доступ: аутентиф.

20. GET /courses/by-tag?name=... — курсы по тегу

    Возвращает курсы с указанным тегом.

    На вход: name (query)

    На выход: List<CourseShortResponse>

    Доступ: аутентиф.

21. PUT /courses/{id} — обновление курса

    Обновляет title/description/теги курса.

    На вход: { "title": String, "description": String, "tagNames": Set<String> } (path: id)

    На выход: CourseShortResponse

    Доступ: владелец/ADMIN

22. DELETE /courses/{id} — удаление курса

    Удаляет курс; запрещено при наличии записей студентов.

    На вход: - (path: id)

    На выход: DefaultSuccessResponse

    Доступ: владелец/ADMIN

23. POST /courses/{id}/tags?name=... — добавить тег к курсу

    Добавляет тег к курсу (создаёт тег, если его нет).

    На вход: name (query) (path: id)

    На выход: CourseShortResponse

    Доступ: владелец/ADMIN

24. DELETE /courses/{id}/tags?name=... — удалить тег из курса

    Удаляет тег из курса.

    На вход: name (query) (path: id)

    На выход: CourseShortResponse

    Доступ: владелец/ADMIN

25. GET /courses/{courseId}/modules — модули курса

    Возвращает модули курса, отсортированные по orderIndex.

    На вход: - (path: courseId)

    На выход: List<ModuleResponse>

    Доступ: аутентиф.

26. POST /courses/{courseId}/modules — добавление модуля

    Добавляет модуль в курс.

    На вход: { "title": String, "description": String, "orderIndex": Integer } (path: courseId)

    На выход: ModuleResponse

    Доступ: владелец/ADMIN

27. GET /courses/{courseId}/modules/{moduleId} — модуль по id

    Возвращает модуль по идентификатору.

    На вход: - (path: courseId, moduleId)

    На выход: ModuleResponse

    Доступ: аутентиф.

28. PUT /courses/{courseId}/modules/{moduleId} — обновление модуля

    Обновляет title/description/orderIndex модуля.

    На вход: { "title": String, "description": String, "orderIndex": Integer } (path: courseId, moduleId)

    На выход: ModuleResponse

    Доступ: владелец/ADMIN

29. DELETE /courses/{courseId}/modules/{moduleId} — удаление модуля

    Удаляет модуль; запрещено при наличии Quiz.

    На вход: - (path: courseId, moduleId)

    На выход: DefaultSuccessResponse

    Доступ: владелец/ADMIN

30. GET /courses/{courseId}/modules/{moduleId}/lessons — уроки модуля

    Возвращает уроки модуля.

    На вход: - (path: courseId, moduleId)

    На выход: List<LessonResponse>

    Доступ: аутентиф.

31. POST /courses/{courseId}/modules/{moduleId}/lessons — добавление урока

    Добавляет урок в модуль.

    На вход: { "title": String, "content": String, "videoUrl": String } (path: courseId, moduleId)

    На выход: LessonResponse

    Доступ: владелец/ADMIN

32. GET /courses/{courseId}/modules/{moduleId}/lessons/{lessonId} — урок по id

    Возвращает урок по идентификатору.

    На вход: - (path: courseId, moduleId, lessonId)

    На выход: LessonResponse

    Доступ: аутентиф.

33. PUT /courses/{courseId}/modules/{moduleId}/lessons/{lessonId} — обновление урока

    Обновляет title/content/videoUrl урока.

    На вход: { "title": String, "content": String, "videoUrl": String } (path: courseId, moduleId, lessonId)

    На выход: LessonResponse

    Доступ: владелец/ADMIN

34. DELETE /courses/{courseId}/modules/{moduleId}/lessons/{lessonId} — удаление урока

    Удаляет урок; запрещено при наличии решений по заданиям.

    На вход: - (path: courseId, moduleId, lessonId)

    На выход: DefaultSuccessResponse

    Доступ: владелец/ADMIN

35. POST /courses/{courseId}/enrollments — запись на курс

    Записывает текущего студента (id из JWT) на курс.

    На вход: - (path: courseId)

    На выход: EnrollmentResponse

    Доступ: STUDENT

36. DELETE /courses/{courseId}/enrollments?studentId=... — отписка от курса

    Отписывает студента (STUDENT — только себя; ADMIN — любого через studentId).

    На вход: studentId (query, опционально) (path: courseId)

    На выход: DefaultSuccessResponse

    Доступ: STUDENT/ADMIN

37. GET /courses/{courseId}/enrollments — записи на курс

    Возвращает список записей на курс.

    На вход: - (path: courseId)

    На выход: List<EnrollmentResponse>

    Доступ: владелец/ADMIN

38. PATCH /courses/{courseId}/enrollments/{enrollmentId}/status — смена статуса записи

    Меняет статус записи (ACTIVE/COMPLETED).

    На вход: { "status": EnrollmentStatus } (path: courseId, enrollmentId)

    На выход: EnrollmentResponse

    Доступ: владелец/ADMIN

39. GET /students/{studentId}/enrollments — курсы студента

    Возвращает курсы, на которые записан студент.

    На вход: - (path: studentId)

    На выход: List<EnrollmentResponse>

    Доступ: сам/ADMIN

40. GET /courses/{courseId}/modules/{moduleId}/lessons/{lessonId}/assignments — задания урока

    Возвращает задания урока.

    На вход: - (path: courseId, moduleId, lessonId)

    На выход: List<AssignmentResponse>

    Доступ: аутентиф.

41. POST /courses/{courseId}/modules/{moduleId}/lessons/{lessonId}/assignments — создание задания

    Создаёт задание к уроку.

    На вход: { "title": String, "description": String, "dueDate": LocalDateTime, "maxScore": Integer } (path: courseId, moduleId, lessonId)

    На выход: AssignmentResponse

    Доступ: владелец/ADMIN

42. GET /courses/{courseId}/modules/{moduleId}/lessons/{lessonId}/assignments/{assignmentId} — задание по id

    Возвращает задание по идентификатору.

    На вход: - (path: courseId, moduleId, lessonId, assignmentId)

    На выход: AssignmentResponse

    Доступ: аутентиф.

43. PUT /courses/{courseId}/modules/{moduleId}/lessons/{lessonId}/assignments/{assignmentId} — обновление задания

    Обновляет title/description/dueDate/maxScore задания.

    На вход: { "title": String, "description": String, "dueDate": LocalDateTime, "maxScore": Integer } (path: courseId, moduleId, lessonId, assignmentId)

    На выход: AssignmentResponse

    Доступ: владелец/ADMIN

44. DELETE /courses/{courseId}/modules/{moduleId}/lessons/{lessonId}/assignments/{assignmentId} — удаление задания

    Удаляет задание; запрещено при наличии решений.

    На вход: - (path: courseId, moduleId, lessonId, assignmentId)

    На выход: DefaultSuccessResponse

    Доступ: владелец/ADMIN

45. POST /assignments/{assignmentId}/submissions — сдача решения

    Сдаёт решение текущего студента (id из JWT) по заданию.

    На вход: { "content": String } (path: assignmentId)

    На выход: SubmissionResponse

    Доступ: STUDENT

46. GET /assignments/{assignmentId}/submissions — решения по заданию

    Возвращает все решения по заданию.

    На вход: - (path: assignmentId)

    На выход: List<SubmissionResponse>

    Доступ: владелец/ADMIN

47. PATCH /assignments/{assignmentId}/submissions/{submissionId}/grade — оценивание решения

    Оценивает решение (0 ≤ score ≤ maxScore).

    На вход: { "score": Integer, "feedback": String } (path: assignmentId, submissionId)

    На выход: SubmissionResponse

    Доступ: владелец/ADMIN

48. DELETE /assignments/{assignmentId}/submissions/{submissionId} — удаление решения

    Удаляет решение.

    На вход: - (path: assignmentId, submissionId)

    На выход: DefaultSuccessResponse

    Доступ: владелец/ADMIN

49. GET /students/{studentId}/submissions — решения студента

    Возвращает все решения студента.

    На вход: - (path: studentId)

    На выход: List<SubmissionResponse>

    Доступ: сам/ADMIN

50. POST /courses/{courseId}/modules/{moduleId}/quiz — создание теста

    Создаёт тест для модуля (один модуль — один тест).

    На вход: { "title": String, "timeLimit": Integer } (path: courseId, moduleId)

    На выход: QuizResponse

    Доступ: владелец/ADMIN

51. GET /courses/{courseId}/modules/{moduleId}/quiz — тест модуля

    Возвращает краткую карточку теста.

    На вход: - (path: courseId, moduleId)

    На выход: QuizResponse

    Доступ: аутентиф.

52. GET /courses/{courseId}/modules/{moduleId}/quiz/structure — структура теста (для преподавателя)

    Возвращает структуру теста с правильными ответами.

    На вход: - (path: courseId, moduleId)

    На выход: QuizStructureResponse

    Доступ: владелец/ADMIN

53. GET /courses/{courseId}/modules/{moduleId}/quiz/take — структура теста (для студента)

    Возвращает структуру теста без isCorrect.

    На вход: - (path: courseId, moduleId)

    На выход: QuizForStudentResponse

    Доступ: аутентиф.

54. POST /courses/{courseId}/modules/{moduleId}/quiz/questions — добавление вопроса

    Добавляет вопрос в тест.

    На вход: { "text": String, "type": QuestionType } (path: courseId, moduleId)

    На выход: QuestionResponse

    Доступ: владелец/ADMIN

55. POST /courses/{courseId}/modules/{moduleId}/quiz/questions/{questionId}/options — добавление варианта ответа

    Добавляет вариант ответа к вопросу.

    На вход: { "text": String, "isCorrect": boolean } (path: courseId, moduleId, questionId)

    На выход: AnswerOptionResponse

    Доступ: владелец/ADMIN

56. POST /courses/{courseId}/modules/{moduleId}/quiz/validate — валидация теста

    Проверяет корректность структуры теста.

    На вход: - (path: courseId, moduleId)

    На выход: DefaultSuccessResponse

    Доступ: владелец/ADMIN

57. POST /courses/{courseId}/modules/{moduleId}/quiz/take — прохождение теста

    Проверяет ответы текущего студента и сохраняет QuizSubmission (score = число полностью правильных вопросов).

    На вход: { "answers": { "questionId": ["optionId", ...] } } (path: courseId, moduleId)

    На выход: QuizSubmissionResponse

    Доступ: STUDENT

58. GET /courses/{courseId}/modules/{moduleId}/quiz/results — результаты по тесту

    Возвращает все результаты по тесту.

    На вход: - (path: courseId, moduleId)

    На выход: List<QuizSubmissionResponse>

    Доступ: владелец/ADMIN

59. GET /courses/{courseId}/modules/{moduleId}/quiz/my-results — результаты текущего студента

    Возвращает результаты текущего студента по тесту.

    На вход: - (path: courseId, moduleId)

    На выход: List<QuizSubmissionResponse>

    Доступ: STUDENT

60. POST /courses/{courseId}/reviews — оставить отзыв

    Оставляет отзыв текущего студента (только если записан на курс).

    На вход: { "rating": int, "comment": String } (path: courseId)

    На выход: CourseReviewResponse

    Доступ: STUDENT

61. GET /courses/{courseId}/reviews — отзывы курса

    Возвращает отзывы курса.

    На вход: - (path: courseId)

    На выход: List<CourseReviewResponse>

    Доступ: аутентиф.

62. PUT /courses/{courseId}/reviews/{reviewId} — обновление отзыва

    Обновляет rating/comment отзыва (только автор или ADMIN).

    На вход: { "rating": Integer, "comment": String } (path: courseId, reviewId)

    На выход: CourseReviewResponse

    Доступ: автор/ADMIN

63. DELETE /courses/{courseId}/reviews/{reviewId} — удаление отзыва

    Удаляет отзыв (только автор или ADMIN).

    На вход: - (path: courseId, reviewId)

    На выход: DefaultSuccessResponse

    Доступ: автор/ADMIN

64. GET /students/{studentId}/reviews — отзывы студента

    Возвращает отзывы, оставленные студентом.

    На вход: - (path: studentId)

    На выход: List<CourseReviewResponse>

    Доступ: сам/ADMIN
```

## 6. Архитектура проекта


Назначение основных слоёв:

- **entities** — ORM-модель: связи 1-1, 1-M, M-M, ленивая загрузка (`fetch = LAZY`)
  для коллекций, каскады (`cascade = ALL`, `orphanRemoval`).


- **repositoreis** — доступ к данным через `JpaRepository`; кастомные методы
  (`findByEmail`, `existsByCourseAndUser`, `findByIdWithModules` с `JOIN FETCH`).


- **services** — бизнес-логика и транзакции: проверки ролей, уникальности,
  каскадное удаление, обход `LazyInitializationException` (инициализация
  коллекций внутри `@Transactional`).


- **controllers** — REST API: маршрутизация, `@PreAuthorize`, `@Valid`,
  маппинг entity → DTO, корректные HTTP-статусы (201/200/204).


- **dto** — отдельные рекорды для запросов/ответов; в ответы не попадают
  ленивые коллекции (иначе — `LazyInitializationException` при сериализации).


- **exceptions** + **handlers** — единая обработка ошибок: `NotFoundException` →
  404, `DuplicateEntityException` → 409, `InvalidOperationException` → 400,
  прочее → 500, с телом `ErrorResponse`.


- **configurations** — инфраструктурные бины: `DataInitializer` (тестовые данные),
  `OpenApiConfig` (Swagger + Bearer), `InitDataProperties`.


- **security** — Безопасность - проверка token на защищеных эндпоинтах.  

---

## 7. Интеграционные тесты

Тесты лежат в `src/test/java/com/example/CoursesService/`. Запускаются на
H2 in-memory (профиль `test`, `src/test/resources/application-test.yaml`),
прод — PostgreSQL.

Запуск всех тестов:

```bash
./mvnw test
```

Только интеграционные + демонстрация lazy:

```
./mvnw test -Dtest="*IntegrationTest,LazyLoadingDemoTest"
```

Общая инфраструктура:

    AbstractIntegrationTest — базовый класс: @SpringBootTest,
    @ActiveProfiles("test"), @Transactional (откат после каждого теста).

    TestDataFactory — создаёт teacher/student/admin/category/course с
    UUID-суффиксами, чтобы не пересекаться по unique-полям.

Что покрыто

CourseCrudIntegrationTest — CRUD курса и каскады:

- создание курса с модулями и уроками (каскадное сохранение)- 
- чтение курса по id; CourseNotFoundException для несуществующего- 
- обновление title/description- 
- каскадное удаление курса (модули + уроки)- 
- запрет удаления курса при наличии Enrollment (CourseHasEnrollmentsException).

EnrollmentIntegrationTest — запись на курс:

- успешная запись (статус ACTIVE); 
- повторная запись → AlreadyEnrolledException (unique-constraint);
- запись пользователя с ролью TEACHER → InvalidOperationException; 
- отписка; отписка не записанного → EnrollmentNotFoundException;
- смена статуса ACTIVE → COMPLETED.

SubmissionIntegrationTest — сдача и оценка решений:

- сдача решения (score = null до проверки);
- повторная сдача → AlreadySubmittedException (unique student+assignment); 
- оценивание (score, feedback); 
- score > maxScore → InvalidOperationException;
- отрицательный score → InvalidOperationException.

QuizIntegrationTest — тесты (Quiz):

- создание теста; повторное создание для модуля → QuizAlreadyExistsForModuleException; 
- валидация структуры (успех); 
- SINGLE_CHOICE с двумя правильными → InvalidOperationException; 
- прохождение: все ответы верные → score = число вопросов; 
- частично верные (MULTIPLE_CHOICE выбран не весь набор) не засчитываются; 
- SINGLE_CHOICE с двумя выбранными → InvalidQuizAnswerException; 
- пропущенный вопрос → InvalidQuizAnswerException; 
- вариант от чужого вопроса → InvalidQuizAnswerException.

CourseReviewIntegrationTest — отзывы:

- оставить отзыв (только если записан на курс); 
- дубликат (unique course+student) → AlreadyReviewedException; 
- rating вне 1..5 → InvalidRatingException; 
- отзыв не записанным студентом → InvalidOperationException.

LazyLoadingDemoTest — демонстрация ленивой загрузки:

- обращение к ленивой коллекции вне транзакции → LazyInitializationException; 
- обход через JOIN FETCH (getByIdWithStructure) — работает после закрытия сессии;
- обращение к коллекции внутри транзакции — работает. 

```yaml
LazyLoadingDemoTest намеренно не помечен @Transactional на классе —
он управляет границами транзакций вручную через TransactionTemplate, 
чтобы показать разницу между «внутри» и «вне» сессии.
```

## 8. CI/CD

При создании Pull Request в GitHub запускаются тесты автоматически 
![img_1.png](img_1.png)

![img_2.png](img_2.png)

![img.png](img.png)

## 9. DOCKER

В проекте описан courses_service_infra/docker-compose.yaml 
внутри docker сборка postgres и самого приложения (с учетом Dockerfile).

Для запуска docker контейнеров создан специальный плагин который прокидывает .env внутрь контейнера

- Для старта postgres: ./mvnw exec:exec@docker-postgres
- Для старта app: ./mvnw exec:exec@docker-app
- Все вместе: ./mvnw exec:exec@docker-up