# KyivUniSport

Інформаційна система проведення змагань студентської Універсіади серед команд закладів вищої освіти м. Києва.
Навчальний проєкт команди «Київський політехнік» (група ІМ-44).

Документи попередніх лабораторних: специфікація вимог (ЛР1), архітектура (ЛР2), план у Jira (ЛР3).

## Технології

| Шар | Стек |
|---|---|
| Backend | Java 21, Spring Boot 3 (Web, Security, Data JPA), JWT |
| Frontend | TypeScript, React 19, Vite, Tailwind CSS, Axios |
| БД | PostgreSQL 16 |
| Інфраструктура | Docker, Docker Compose, Nginx, GitHub Actions |

## Структура репозиторію

```
kyivunisport/
├── backend/                       # Spring Boot (REST API)
│   ├── src/main/java/ua/kpi/kyivunisport/
│   │   ├── auth/  tournament/  registration/  match/
│   │   ├── scheduling/  protocol/  standings/  reporting/  audit/
│   │   └── common/                # безпека, обробка помилок
│   ├── src/main/resources/application.yml
│   └── src/test/java/...          # модульні тести
├── frontend/                      # React SPA
│   └── src/ (api/, pages/, types.ts)
├── docs/                          # ARCHITECTURE.md, CONTRIBUTING.md
├── .github/workflows/ci.yml       # збірка і тести на кожен PR
├── docker-compose.yml
└── README.md
```

Опис модулів та застосування принципів SOLID: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
Правила роботи з гілками й код-рев'ю: [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md).

## Запуск

### Усе разом (Docker Compose)
```bash
cp .env.example .env      # за потреби змініть паролі
docker compose up --build
```
Застосунок: http://localhost, перевірка бекенду: http://localhost/api/public/tournaments.

### Локальна розробка
```bash
# 1) база даних
docker compose up db -d

# 2) бекенд (порт 8080), потрібен JDK 21 і Maven
cd backend && mvn spring-boot:run

# 3) фронтенд (порт 5173, /api проксіюється на 8080), потрібен Node.js 20
cd frontend && npm install && npm run dev
```

### Тести
```bash
cd backend && mvn test          # модульні тести бізнес-логіки
cd frontend && npm run build    # перевірка типів TypeScript і збірка
```

## Команда та ролі

| Учасник | Роль | Зона відповідальності в коді |
|---|---|---|
| Тетерук Дарія | Team Lead / бізнес-аналітик | вимоги, беклог, документація (`docs/`), огляди PR |
| Студент 1 | Backend-розробник, архітектор БД | `backend/`: `auth`, `tournament`, `registration`, `standings`, `protocol` |
| Студент 2 | Frontend-розробник (UI/UX) | `frontend/`: сторінки, компоненти, макети |
| Студент 3 | QA-інженер / системний аналітик | `src/test`, CI (`.github/`), тест-кейси |

> Замініть «Студент 1/2/3» на імена учасників і додайте посилання на їхні GitHub-профілі.

## Статус
Закладено базову структуру: доменна модель, шари модулів, ключова бізнес-логіка з покриттям тестами
(правила очок, життєвий цикл заявки, перевірка конфліктів розкладу, блокування протоколу).
Решта функціональності розплановано в Jira за спринтами.
