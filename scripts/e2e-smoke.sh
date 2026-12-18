#!/usr/bin/env bash
# Наскрізний сценарій проти запущеної системи: docker compose up --build, потім ./scripts/e2e-smoke.sh
# Потрібні curl і jq. Скрипт можна запускати повторно (унікальні адреси пошти).
set -euo pipefail
BASE=${BASE:-http://localhost}
ADMIN_EMAIL=${ADMIN_EMAIL:-admin@kyivunisport.local}
ADMIN_PASSWORD=${ADMIN_PASSWORD:-admin12345}
S=$(date +%s)
TMP=$(mktemp -d)
printf '%%PDF-1.4\n%%test\n' > "./med.pdf"

post() { # token path body
  curl -sS -f -X POST -H "Authorization: Bearer $1" -H 'Content-Type: application/json; charset=utf-8' "$BASE$2" -d "$3"
}
login() { curl -sS -f -X POST -H 'Content-Type: application/json; charset=utf-8' "$BASE/api/auth/login" \
  -d "{\"email\":\"$1\",\"password\":\"$2\"}" | jq -r .token | tr -d "\r\n" | tr -d "\r\n"; }

echo "1. Вхід організатора"; ADMIN=$(login "$ADMIN_EMAIL" "$ADMIN_PASSWORD")
echo "2. Реєстрація Coachа й судді"
post "$ADMIN" /api/users "{\"email\":\"coach$S@test.local\",\"password\":\"password123\",\"role\":\"COACH\"}" > /dev/null
post "$ADMIN" /api/users "{\"email\":\"ref$S@test.local\",\"password\":\"password123\",\"role\":\"REFEREE\"}" > /dev/null
COACH=$(login "coach$S@test.local" password123); REF=$(login "ref$S@test.local" password123)

echo "3. Турнір і зал"
TID=$(post "$ADMIN" /api/tournaments '{"name":"Universiada (smoke)","sport":"Volleyball","startDate":"2027-03-01","endDate":"2027-03-31"}' | jq -r .id | tr -d "\r\n" | tr -d "\r\n")
VID=$(post "$ADMIN" /api/venues '{"name":"KPI Sport Complex","address":"Kyiv"}' | jq -r .id | tr -d "\r\n" | tr -d "\r\n")

team() { # name university
  local tid; tid=$(post "$COACH" /api/teams "{\"name\":\"$1\",\"university\":\"$2\",\"coachName\":\"Coach\"}" | jq -r .id | tr -d "\r\n" | tr -d "\r\n")
  for n in 1 2 3 4 5 6 7 8; do
    local pid; pid=$(post "$COACH" "/api/teams/$tid/players" \
      "{\"fullName\":\"$1 player $n\",\"faculty\":\"FIOT\",\"studentCardNo\":\"$S-$tid-$n\",\"shirtNumber\":$n,\"playingPosition\":\"Attacker\"}" | jq -r .id | tr -d "\r\n" | tr -d "\r\n")
    curl -sS -f -X POST -H "Authorization: Bearer $COACH" -F "medicalCertificate=@$TMP/med.pdf;type=application/pdf" \
      "$BASE/api/players/$pid/documents" > /dev/null
    curl -sS -f -X POST -H "Authorization: Bearer $ADMIN" "$BASE/api/players/$pid/medical-clearance" > /dev/null
  done
  local aid; aid=$(post "$COACH" /api/applications "{\"teamId\":$tid,\"tournamentId\":$TID}" | jq -r .id | tr -d "\r\n" | tr -d "\r\n")
  curl -sS -f -X POST -H "Authorization: Bearer $COACH" "$BASE/api/applications/$aid/submit" > /dev/null
  curl -sS -f -X POST -H "Authorization: Bearer $ADMIN" "$BASE/api/applications/$aid/approve" > /dev/null
  echo "$tid"
}
echo "4. Команди, гравці, допуск, заявки"
A=$(team "KPI-$S" "KPI ім. Ігоря Сікорського" | tail -1)
B2=$(team "KNU-$S" "KNU ім. Тараса Шевченка" | tail -1)

echo "5. Розклад"
MID=$(post "$ADMIN" /api/matches "{\"tournamentId\":$TID,\"stage\":\"GROUP\",\"homeTeamId\":$A,\"awayTeamId\":$B2,\"venueId\":$VID,\"startsAt\":\"2027-03-10T10:00:00\"}" | jq -r .id | tr -d "\r\n" | tr -d "\r\n")
CODE=$(curl -s -o /dev/null -w '%{http_code}' -X POST -H "Authorization: Bearer $ADMIN" -H 'Content-Type: application/json; charset=utf-8' \
  "$BASE/api/matches" -d "{\"tournamentId\":$TID,\"stage\":\"GROUP\",\"homeTeamId\":$B2,\"awayTeamId\":$A,\"venueId\":$VID,\"startsAt\":\"2027-03-10T11:00:00\"}")
[ "$CODE" = "409" ] && echo "   конфлікт залу виявлено (409) ✔" || { echo "очікували 409, отримали $CODE"; exit 1; }

echo "6. Протокол 3:1 і затвердження"
for s in "25 20" "25 22" "18 25" "25 19"; do set -- $s
  post "$REF" "/api/matches/$MID/sets" "{\"homePoints\":$1,\"awayPoints\":$2}" > /dev/null; done
post "$REF" "/api/matches/$MID/protocol/approve" '{}' > /dev/null
CODE=$(curl -s -o /dev/null -w '%{http_code}' -X POST -H "Authorization: Bearer $REF" -H 'Content-Type: application/json; charset=utf-8' \
  "$BASE/api/matches/$MID/sets" -d '{"homePoints":25,"awayPoints":10}')
[ "$CODE" = "409" ] && echo "   протокол заблоковано (409) ✔" || { echo "очікували 409, отримали $CODE"; exit 1; }

echo "7. Турнірна таблиця (публічно, без токена)"
curl -sS -f "$BASE/api/public/standings/$TID" | tee "$TMP/table.json" | jq -c '.[] | {teamName, points}'
[ "$(jq '.[0].points' "$TMP/table.json")" = "3" ] && echo "   3 очки переможцю ✔"

echo "8. Експорт PDF"
curl -sS -f -o "$TMP/standings.pdf" "$BASE/api/public/reports/standings/$TID"
[ "$(head -c 4 "$TMP/standings.pdf")" = "%PDF" ] && echo "   PDF сформовано ✔"
echo "9. Додатковий матч без протоколу (для демонстрації екрана судді в інтерфейсі)"
MID2=$(post "$ADMIN" /api/matches "{\"tournamentId\":$TID,\"stage\":\"GROUP\",\"homeTeamId\":$B2,\"awayTeamId\":$A,\"venueId\":$VID,\"startsAt\":\"2027-03-12T10:00:00\"}" | jq -r .id | tr -d "\r\n" | tr -d "\r\n")
echo
echo "ГОТОВО: наскрізний сценарій пройдено"
echo "Турнір: $TID | матч із затвердженим протоколом: $MID | вільний матч для екрана судді: $MID2"
echo "Суддя для входу в інтерфейс: ref$S@test.local / password123"
echo "Coach: coach$S@test.local / password123"
