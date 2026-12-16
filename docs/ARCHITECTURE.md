# Архітектура коду

Модульний моноліт (ЛР2): один Spring Boot застосунок, у ньому незалежні пакети-модулі
за доменами; фронтенд — окремий SPA. Діаграми компонентів, розгортання, класів,
послідовностей і станів — у звіті ЛР2.

## Модулі бекенду (`backend/src/main/java/ua/kpi/kyivunisport`)

| Пакет | Відповідальність | Вимоги |
|---|---|---|
| `auth` | вхід, ролі, JWT-фільтр, реєстрація користувачів | FR-01, NFR-04 |
| `tournament` | турніри, регламент | FR-02 |
| `registration` | команди, гравці, документи, життєвий цикл заявки | FR-03, FR-04, FR-05 |
| `match` | спільна доменна модель матчу, партій, залів | FR-06, FR-07 |
| `scheduling` | календар, перевірка зайнятості залу, фільтри, довідник залів | FR-06, FR-09 |
| `protocol` | електронний протокол, блокування, виправлення з аудитом | FR-07, CON-03 |
| `standings` | перерахунок і кеш турнірної таблиці | FR-08, NFR-01 |
| `reporting` | PDF-звіти (OpenPDF) | FR-10 |
| `audit` | журнал аудиту | CON-03 |
| `common` | безпека, кеш, обробка помилок | NFR-04 |

Шари всередині модуля: `Controller` → `Service` → `Repository` → `Entity`.

## Точки інтеграції між модулями

| Звідки | Куди | Як |
|---|---|---|
| `protocol` | `standings` | `StandingsService.rebuild(...)` в одній транзакції із затвердженням |
| `protocol` | `audit` | `AuditService.record(...)` при виправленні протоколу |
| `protocol` → `standings` | кеш | подія `StandingsChangedEvent`, кеш скидається після коміту |
| `scheduling` | `registration` | розклад лише для команд із заявкою `APPROVED` |
| `registration` | `tournament` | заявка прив'язана до наявного турніру |
| `reporting` | `standings`, `match`, `registration` | читання даних для PDF |
| `auth` | усі контролери | `JwtAuthenticationFilter` + `@PreAuthorize` за ролями |

## Як застосовано SOLID

- **S — Single Responsibility.** `ScheduleConflictChecker` лише перевіряє перетин інтервалів;
  `TeamApplication` лише керує станами заявки; контролери лише приймають і повертають DTO.
- **O — Open/Closed.** Нарахування очок: інтерфейс `ScoringPolicy` + `VolleyballScoringPolicy`.
  Баскетбол додається новим класом без змін у `StandingsService`.
- **L — Liskov Substitution.** Будь-яка реалізація `ScoringPolicy`, `DocumentStorage` чи `ReportGenerator`
  підставляється замість іншої без зміни поведінки клієнтського коду.
- **I — Interface Segregation.** `ReportGenerator`, `TokenService`, `ScoringPolicy`, `DocumentStorage` —
  вузькі інтерфейси.
- **D — Dependency Inversion.** `AuthService` залежить від `TokenService`, `TeamService` — від `DocumentStorage`,
  `StandingsService` — від `ScoringPolicy` (через `ScoringPolicyRegistry`).

## Відомі обмеження
- Немає окремої сутності «група»: поділ за стадіями (`GROUP`/`PLAYOFF`), одна таблиця на турнір.
- Тренер може працювати з будь-якою командою: перевірка «власної команди» не реалізована.
- Схема БД створюється Hibernate (`ddl-auto: update`); для production потрібні міграції Flyway.
- Не перевіряється формат партії (25 очок із різницею у 2): лише хто виграв партію.
