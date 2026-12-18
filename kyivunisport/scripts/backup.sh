#!/usr/bin/env bash
# Резервна копія для Linux/macOS/Git Bash: bash scripts/backup.sh  (WITH_DB=1 — додатково pg_dump через Docker Compose)
set -euo pipefail
BASE=${BASE:-http://127.0.0.1:8080}
OUT=${OUT:-backups}
mkdir -p "$OUT"
TS=$(date +%Y%m%d_%H%M%S)
{
  echo '{'
  echo "\"exportedAt\": \"$(date -Iseconds)\","
  echo "\"tournaments\": $(curl -sS "$BASE/api/public/tournaments"),"
  echo "\"teams\": $(curl -sS "$BASE/api/public/teams"),"
  echo "\"venues\": $(curl -sS "$BASE/api/public/venues"),"
  echo "\"matches\": $(curl -sS "$BASE/api/public/matches")"
  echo '}'
} > "$OUT/kyivunisport_backup_$TS.json"
echo "JSON-копію збережено: $OUT/kyivunisport_backup_$TS.json"
if [ "${WITH_DB:-0}" = "1" ]; then
  docker compose exec -T db pg_dump -U kyiviunisport kyiviunisport > "$OUT/kyivunisport_db_$TS.sql"
  echo "Дамп бази збережено: $OUT/kyivunisport_db_$TS.sql"
fi
find "$OUT" -type f -mtime +30 -delete
