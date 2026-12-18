# KyivUniSport

Інформаційна система проведення змагань студентської Універсіади серед команд закладів вищої освіти м. Києва.
Навчальний проєкт команди «Київський політехнік» (група ІМ-44).

Документи попередніх лабораторних: специфікація вимог (ЛР1), архітектура (ЛР2), план у Jira (ЛР3).

## Інтерфейс за ролями

| Роль | Що доступно на сайті |
|---|---|
| Гість | турнірна таблиця з експортом у PDF, розклад і результати з фільтрами |
| Тренер | «Команди й заявки»: команда, склад, скани й довідки, створення та подання заявки |
| Суддя-секретар | «Протокол»: додавання матчів у розклад, внесення партій, затвердження протоколу, перерахунок таблиці |
| Організатор | «Адміністрування»: заявки команд (допуск гравців, схвалення, повернення), турніри, зали, користувачі, виправлення протоколів, журнал аудиту; також «Команди й заявки» замість тренера |

## Можливості

- Вхід за e-mail і паролем, ролі: організатор, тренер, суддя, гравець; гості мають публічний доступ.
- Турніри, команди, картки гравців із завантаженням сканів, заявки з модерацією (мандатна комісія).
- Розклад матчів із перевіркою зайнятості залу, публічні фільтри за турніром, стадією, університетом, датами.
- Електронний протокол за партіями, автоматичний перерахунок таблиці, блокування протоколу.
- Виправлення затвердженого протоколу лише організатором із записом у журнал аудиту.
- PDF-документи: заявка команди, протокол матчу, турнірна таблиця.

## Технології

| Шар | Стек |
|---|---|
| Backend | Java 21, Spring Boot 3.3 (Web, Security, Data JPA, Cache, Actuator), JWT (jjwt), OpenPDF, Caffeine |
| Frontend | TypeScript, React 19, Vite, Tailwind CSS 3, Axios |
| БД | PostgreSQL 16 (у тестах H2) |
| Інфраструктура | Docker, Docker Compose, Nginx, GitHub Actions, Dependabot |

## Структура репозиторію

```
kyivunisport/
├── backend/                       # Spring Boot (REST API)
│   ├── src/main/java/ua/kpi/kyivunisport/
│   │   ├── auth/  tournament/  registration/  match/
│   │   ├── scheduling/  protocol/  standings/  reporting/  audit/
│   │   └── common/                # безпека, кеш, обробка помилок
│   ├── src/main/resources/        # application.yml, шрифти для PDF
│   └── src/test/                  # модульні й інтеграційний тести
├── frontend/                      # React SPA (pages/, api/)
├── docs/                          # ARCHITECTURE.md, CONTRIBUTING.md, postman/, load/
├── scripts/e2e-smoke.sh           # наскрізний сценарій проти запущеної системи
├── .github/                       # CI (ci.yml) та Dependabot
├── docker-compose.yml
└── README.md
```

## Запуск інтегрованої системи

### Усе разом (Docker Compose)
```bash
cp .env.example .env      # змініть паролі та APP_JWT_SECRET
docker compose up --build
```
- Застосунок: http://localhost
- Перший користувач: `admin@kyivunisport.local`, пароль із `APP_ADMIN_PASSWORD` (за замовчуванням `admin12345`, **змініть**).
- Стан бекенду перевіряє healthcheck контейнера (`/actuator/health` усередині мережі Docker).

Контейнери: `db` (PostgreSQL), `backend` (Spring Boot), `web` (Nginx зі збіркою React і проксі `/api`),
`backup` (щоденний `pg_dump`). Томи: `pgdata`, `uploads`, папка `./backups`.

### Локальна розробка
```bash
docker compose up db -d                   # 1) база даних (порт 5432 треба відкрити або змінити URL)
cd backend && mvn spring-boot:run         # 2) бекенд на :8080 (JDK 21, Maven)
cd frontend && npm install && npm run dev # 3) фронтенд на :5173, /api проксіюється на :8080 (Node 20)
```

## Керування залежностями

- **Backend:** версії бібліотек Spring, Hibernate, Caffeine, H2 задає `spring-boot-starter-parent 3.3.5`
  (єдина узгоджена збірка). Явно зафіксовано лише `jjwt` (0.12.6) і `openpdf` (1.3.43) у `pom.xml`.
- **Frontend:** діапазони версій у `package.json`, точні версії зафіксовано в `package-lock.json`;
  CI використовує `npm ci`, тому збірка відтворювана.
- **Docker:** базові образи прив'язані до мажорних версій (`postgres:16`, `eclipse-temurin:21`, `node:20`, `nginx:1.27`).
- **Оновлення:** `.github/dependabot.yml` щотижня створює PR для Maven, npm, Docker і GitHub Actions.

## Тестування

Докладно: [docs/TESTING.md](docs/TESTING.md).

| Рівень | Що перевіряє | Команда |
|---|---|---|
| Модульні (JUnit 5, Mockito) | правила очок, стани заявки, JWT, фільтр безпеки, сховище файлів, розрахунок таблиці | `cd backend && mvn test` |
| Компонентні (Spring Boot + MockMvc + H2) | HTTP-коди, формат JSON, ролі (401/403/409/422), протокол, PDF | `cd backend && mvn verify` |
| Інтеграційний | наскрізний сценарій модулів на реальному контексті Spring | `cd backend && mvn verify` |
| Покриття бекенду | JaCoCo: `backend/target/site/jacoco/index.html` | `cd backend && mvn verify` |
| Тести фронтенду (Vitest) | API-клієнт, сторінки, розмежування ролей у меню; покриття у `frontend/coverage` | `cd frontend && npm run test:coverage` |
| Системний (HTTP) | той самий сценарій через REST на запущеному стенді | Windows: `.\scripts\e2e-smoke.ps1`; Linux/macOS: `bash scripts/e2e-smoke.sh` (curl, jq) |
| Postman | запити з автоматичними перевірками статусу й JSON | `docs/postman/KyivUniSport.postman_collection.json` |
| Навантажувальний (k6) | NFR-01: 500 користувачів, p95 ≤ 250 мс | `k6 run docs/load/standings.js` |

CI (`.github/workflows/ci.yml`) на кожен push і PR виконує `mvn verify`, `npm run build` і `npm run test:coverage`
та зберігає звіти покриття як артефакти.

## Огляд API

| Метод і шлях | Роль | Призначення |
|---|---|---|
| `POST /api/auth/login` | публічно | вхід, повертає JWT |
| `POST /api/users` | ADMIN | створити користувача з роллю |
| `GET /api/public/tournaments`, `POST /api/tournaments` | публічно / ADMIN | турніри (FR-02) |
| `GET/POST /api/public/venues`, `POST /api/venues` | публічно / ADMIN | довідник залів |
| `POST /api/teams`, `POST /api/teams/{id}/players` | COACH, ADMIN | команди й картки гравців (FR-03, FR-04) |
| `POST /api/players/{id}/documents` | COACH, ADMIN | завантаження скану квитка й медичної довідки |
| `POST /api/players/{id}/medical-clearance` | ADMIN | підтвердження медичного допуску |
| `POST /api/applications`, `/{id}/submit` | COACH, ADMIN | створення й подання заявки (FR-03) |
| `POST /api/applications/{id}/approve`, `/return` | ADMIN | модерація заявки (FR-05) |
| `POST /api/matches` | ADMIN, REFEREE | призначити матч із перевіркою залу (FR-06) |
| `GET /api/public/tournaments/{id}/teams` | публічно | команди зі схваленою заявкою (для розкладу) |
| `POST /api/tournaments/{id}/standings/recalculate` | ADMIN, REFEREE | повний перерахунок таблиці з усіх затверджених матчів |
| `GET /api/applications`, `GET /api/applications/by-team/{id}` | ADMIN / COACH, ADMIN | перегляд заявок |
| `GET /api/audit` | ADMIN | журнал аудиту виправлень (CON-03) |
| `GET /api/public/matches?tournamentId&stage&university&from&to` | публічно | розклад із фільтрами (FR-09) |
| `POST /api/matches/{id}/sets`, `/protocol/approve` | REFEREE | протокол (FR-07) |
| `POST /api/matches/{id}/protocol/correct` | ADMIN | виправлення протоколу з аудитом (CON-03) |
| `GET /api/public/standings/{tournamentId}` | публічно | турнірна таблиця (FR-08) |
| `GET /api/public/reports/standings/{id}`, `/api/reports/matches/{id}`, `/api/reports/applications/{id}` | публічно / авторизовані | PDF (FR-10) |

## Виконання вимог

### Функціональні

| Вимога | Реалізація | Перевірка |
|---|---|---|
| FR-01 Автентифікація | `auth`: BCrypt, JWT, `JwtAuthenticationFilter`, ролі | smoke-скрипт, Postman |
| FR-02 Турніри | `tournament`, регламент очок через `ScoringPolicy` | інтеграційний тест |
| FR-03 Заявка команди | `registration`: 8–16 гравців, стани заявки | `TeamApplicationTest`, інтеграційний тест |
| FR-04 Картка студента | `Player`, скани, медичний допуск, номер 1–99 | інтеграційний тест, smoke |
| FR-05 Модерація заявок | схвалення (лише з меддопуском усіх гравців) або повернення з коментарем | інтеграційний тест |
| FR-06 Розклад | `scheduling`: перевірка зайнятості залу, лише допущені команди | `ScheduleConflictCheckerTest`, інтеграційний тест |
| FR-07 Протокол | `protocol`: партії, затвердження | інтеграційний тест |
| FR-08 Таблиця | `standings`: перерахунок із усіх затверджених матчів | `VolleyballScoringPolicyTest`, інтеграційний тест |
| FR-09 Фільтри | розклад за турніром, стадією, університетом, датами; окремої «групи» немає | інтеграційний тест |
| FR-10 PDF | `reporting`: заявка, протокол, таблиця (кирилиця, шрифт вбудовано) | інтеграційний тест (заголовок `%PDF`) |

### Нефункціональні та обмеження

| Вимога | Що зроблено | Статус перевірки |
|---|---|---|
| NFR-01 ≤ 250 мс, 500 користувачів | кеш Caffeine для таблиці з інвалідацією після коміту, стиснення відповідей | сценарій k6 готовий, вимірювання на стенді не проводились |
| NFR-02 ≤ 2 с на 4G | gzip і довге кешування статики в Nginx, production-збірка Vite | вимірювання не проводились |
| NFR-03 uptime ≥ 99,8% | `restart: unless-stopped`, healthcheck БД і бекенду, `/actuator/health` | довгострокове спостереження не проводилось |
| NFR-04 безпека | BCrypt, JWT, `@PreAuthorize`, публічні DTO без номерів квитків і медданих; HTTPS/TLS 1.3 — шаблон конфігурації Nginx | TLS потребує сертифіката й вмикається на production |
| NFR-05 адаптивність | Tailwind, mobile-first сторінка протоколу | ручна перевірка в браузерах не проводилась |
| NFR-06 цілісність і бекапи | транзакції, сервіс `backup` щодня о 03:00, 30 днів | перевірте розклад у `docker compose logs backup` |
| CON-01 SPA + REST | React SPA + Spring REST API | — |
| CON-02 українська мова | інтерфейс, повідомлення про помилки, PDF | — |
| CON-03 блокування протоколу | `Match.lock()`, виправлення лише `ADMIN` через `/protocol/correct` + `AuditService` | інтеграційний тест |

## Команда та ролі

| Учасник | Роль | Зона відповідальності |
|---|---|---|
| Тетерук Дарія | Team Lead / бізнес-аналітик | вимоги, беклог, документація, огляди PR |
| Студент 1 | Backend-розробник, архітектор БД | `backend/`: модулі домену, безпека, база даних |
| Студент 2 | Frontend-розробник (UI/UX) | `frontend/`: сторінки, макети |
| Студент 3 | QA-інженер / системний аналітик | тести, CI, `scripts/`, `docs/load` |

> Замініть «Студент 1/2/3» на імена учасників і додайте посилання на їхні GitHub-профілі.

## Відомі обмеження
Див. [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md): немає сутності «група», не перевіряється належність команди тренеру,
схема БД керується Hibernate замість міграцій Flyway.
