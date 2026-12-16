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
./scripts/e2e-smoke.sh                  # системний сценарій (потрібен запущений docker compose)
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
| ST-01 | Гість дивиться таблицю | відкрити http://localhost, вкладка «Таблиця» | видно команди й очки без входу |
| ST-02 | Гість фільтрує розклад | вкладка «Розклад», ввести «КПІ» в «Університет» | лише матчі за участі КПІ |
| ST-03 | Експорт таблиці в PDF | «Завантажити PDF» | завантажено PDF із кирилицею |
| ST-04 | Невірний пароль | «Вхід», ввести хибний пароль | повідомлення «Невірна пошта або пароль» |
| ST-05 | Суддя вносить рахунок | увійти як суддя, вкладка «Протокол», номер вільного матчу, 25 і 20, «Додати партію» | «Партію додано» |
| ST-06 | Розмежування ролей | увійти як тренер | вкладки «Протокол» немає |
| ST-07 | Блокування протоколу | суддя повторно вносить партію в затверджений матч | «Операцію відхилено…» |
| ST-08 | Наскрізний сценарій | `./scripts/e2e-smoke.sh` | «ГОТОВО: наскрізний сценарій пройдено» |
| ST-09 | Вузький екран | DevTools, ширина 360 px | вміст без горизонтальної прокрутки сторінки |
