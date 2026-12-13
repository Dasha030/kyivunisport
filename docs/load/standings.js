// NFR-01: 500 одночасних користувачів, відповідь на перегляд таблиці ≤ 250 мс (p95).
// Запуск: k6 run -e BASE=http://localhost -e TOURNAMENT=1 docs/load/standings.js
import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  stages: [
    { duration: '30s', target: 500 },
    { duration: '1m', target: 500 },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<250'],
    http_req_failed: ['rate<0.01'],
  },
};

const BASE = __ENV.BASE || 'http://localhost';
const TOURNAMENT = __ENV.TOURNAMENT || '1';

export default function () {
  const res = http.get(`${BASE}/api/public/standings/${TOURNAMENT}`);
  check(res, { 'статус 200': (r) => r.status === 200 });
  sleep(1);
}
