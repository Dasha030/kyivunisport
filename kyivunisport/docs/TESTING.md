# Тестування й валідація (ЛР6)

## Стратегія
Піраміда тестів: багато швидких модульних тестів → компонентні тести REST API → кілька системних сценаріїв.
Принцип «Test Early, Test Often»: усе, крім системних сценаріїв, запускається автоматично в CI на кожен push і PR.

| Рівень | Бекенд | Фронтенд | Де лежить |
|---|---|---|---|
| Модульний | JUnit 5, Mockito, AssertJ | Vitest | `backend/src/test/java/...`, `frontend/src/**/*.test.ts(x)` |
| Компонентний | Spring Boot + MockMvc + H2: ролі, коди відповідей, JSON | Vitest + Testing Library: сторінки з підміненим API | `AuthSecurityApiTest`, `ProtocolApiTest`, `IntegrationFlowTest` |
| Системний | `scripts/e2e-smoke.sh`, колекція Postman із перевірками | — | `scripts/`, `docs/postman/` |
| Нефункціональний | k6 (NFR-01), Lighthouse (NFR-02), `docker stats` | — | `docs/load/` |

## Запуск
```bash
cd backend && mvn verify                # усі тести + звіт покриття: backend/target/site/jacoco/index.html
cd frontend && npm run test:coverage    # тести фронтенду + покриття: frontend/coverage/index.html
# Windows PowerShell:
.\scripts\e2e-smoke.ps1                # системний сценарій (потрібен запущений бекенд)
# Linux/macOS/Git Bash:
bash scripts/e2e-smoke.sh
k6 run -e BASE=http://localhost -e TOURNAMENT=1 docs/load/standings.js
```

## Карта тестів
| Модуль | Модульні тести | Компонентні / інтеграційні |
|---|---|---|
| auth | `JwtTokenServiceTest`, `JwtAuthenticationFilterTest`, `AuthServiceTest` | `AuthSecurityApiTest` |
| tournament | `TournamentServiceTest` | `AuthSecurityApiTest`, `IntegrationFlowTest` |
| registration | `TeamApplicationTest`, `PlayerTest`, `ApplicationServiceTest`, `TeamServiceTest`, `LocalDocumentStorageTest` | `IntegrationFlowTest` |
| match, protocol | `MatchDomainTest`, `ProjectStructureSmokeTest` | `ProtocolApiTest`, `IntegrationFlowTest` |
| scheduling | `ScheduleConflictCheckerTest` | `ProtocolApiTest`, `IntegrationFlowTest` |
| standings | `VolleyballScoringPolicyTest`, `MatchScoreTest`, `ScoringPolicyRegistryTest`, `StandingsServiceTest` | `ProtocolApiTest`, `IntegrationFlowTest` |
| reporting | — | `IntegrationFlowTest`, `ProtocolApiTest` (PDF) |
| frontend | `client`, `auth`, `matches`, `readonly` (API) | сторінки Login, Standings, Schedule, Protocol, App |

## Системні тест-кейси (виконуються вручну в браузері на запущеному стенді)
| № | Сценарій | Кроки | Очікуваний результат |
|---|---|---|---|
| ST-01 | Гість дивиться таблицю | відкрити сайт, вкладка «Таблиця» | видно команди й очки без входу |
| ST-02 | Гість фільтрує розклад | «Розклад», ввести «КПІ» в «Університет» | лише матчі за участі КПІ |
| ST-03 | Експорт таблиці в PDF | «Завантажити PDF» | завантажено PDF із кирилицею |
| ST-04 | Невірний пароль | «Вхід», хибний пароль | «Невірна пошта або пароль» |
| ST-05 | Розмежування ролей | увійти як тренер, потім як гість | немає вкладок «Протокол» і «Адміністрування» |
| ST-06 | Організатор створює турнір і зал | «Адміністрування» → «Турніри», «Зали» | турнір і зал з'явилися у списках |
| ST-07 | Організатор створює суддю й тренера | «Адміністрування» → «Користувачі» | повідомлення про створення, вхід новим користувачем працює |
| ST-08 | Тренер збирає заявку | «Команди й заявки»: створити команду, 8 гравців, завантажити довідки, створити й подати заявку | заявка «На розгляді» |
| ST-09 | Мандатна комісія | «Адміністрування» → «Заявки команд»: підтвердити допуск гравців, «Схвалити заявку» | заявка «Схвалено»; без допуску схвалення відхиляється |
| ST-10 | Суддя ставить матч у розклад | «Протокол» → «Новий матч» | матч у списку; той самий зал і час повторно — повідомлення «Зал зайнятий» |
| ST-11 | Суддя веде протокол | вибрати матч, додати 3–4 партії, «Затвердити протокол» | статус «Затверджено», рахунок і очки в таблиці |
| ST-12 | Блокування протоколу | спробувати додати партію до затвердженого матчу | форма внесення недоступна |
| ST-13 | Виправлення протоколу | організатор: «Виправлення» → матч → нові партії й причина | таблиця змінилась, запис у «Журналі аудиту» |
| ST-14 | Наскрізний сценарій | `.\scripts\e2e-smoke.ps1` (Windows) або `bash scripts/e2e-smoke.sh` | «ГОТОВО: наскрізний сценарій пройдено» |
| ST-15 | Вузький екран | DevTools, ширина 360 px | без горизонтальної прокрутки сторінки |

## Резервне копіювання (NFR-06)
`.\scripts\backup.ps1` (Windows) або `bash scripts/backup.sh` зберігає JSON зі станом турнірів, команд, залів, матчів і таблиць;
з ключем `-WithDatabase` (`WITH_DB=1`) додатково робить `pg_dump` через Docker Compose. У `docker-compose.yml` також є сервіс `backup` (щодня о 03:00).
