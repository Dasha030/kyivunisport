# Архітектура коду

Модульний моноліт (ЛР2): один Spring Boot застосунок, у ньому незалежні пакети-модулі
за доменами; фронтенд — окремий SPA. Діаграми компонентів, розгортання, класів,
послідовностей і станів — у звіті ЛР2.

## Модулі бекенду (`backend/src/main/java/ua/kpi/kyivunisport`)

| Пакет | Відповідальність | Вимоги |
|---|---|---|
| `auth` | вхід, ролі, видача JWT | FR-01, NFR-04 |
| `tournament` | турніри, регламент | FR-02 |
| `registration` | команди, гравці, життєвий цикл заявки | FR-03, FR-04, FR-05 |
| `match` | спільна доменна модель матчу, партій, залів | FR-06, FR-07 |
| `scheduling` | календар і перевірка зайнятості залу | FR-06 |
| `protocol` | електронний протокол, блокування | FR-07, CON-03 |
| `standings` | турнірна таблиця, нарахування очок | FR-08 |
| `reporting` | PDF-звіти (контракт і заглушка) | FR-10 |
| `audit` | журнал аудиту | CON-03 |
| `common` | безпека, обробка помилок | NFR-04 |

Шари всередині модуля: `Controller` → `Service` → `Repository` → `Entity`.

## Як застосовано SOLID

- **S — Single Responsibility.** `ScheduleConflictChecker` лише перевіряє перетин часових інтервалів;
  `TeamApplication` лише керує станами заявки; контролери лише приймають і повертають DTO.
- **O — Open/Closed.** Нарахування очок: інтерфейс `ScoringPolicy` + `VolleyballScoringPolicy`.
  Баскетбол додається новим класом без змін у `StandingsService`.
- **L — Liskov Substitution.** Будь-яка реалізація `ScoringPolicy` або `ReportGenerator`
  підставляється замість іншої без зміни поведінки клієнтського коду.
- **I — Interface Segregation.** `ReportGenerator` (звіти), `TokenService` (токени), `ScoringPolicy` (очки) —
  вузькі інтерфейси, клієнти не залежать від зайвих методів.
- **D — Dependency Inversion.** `AuthService` залежить від `TokenService`, а не від JWT-бібліотеки;
  `StandingsService` залежить від `ScoringPolicy` через `ScoringPolicyRegistry`.

## Що ще не реалізовано (беклог)
JWT-фільтр (KUS FR-01), міграції Flyway, виправлення протоколу з аудитом (CON-03), кеш таблиць,
PDF-звіти, модерація заявок з UI, завантаження файлів. Задачі розподілені за спринтами в Jira (ЛР3).

...
