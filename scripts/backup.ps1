# Резервна копія даних турніру (NFR-06) для Windows PowerShell.
# Запуск:  .\scripts\backup.ps1                       (експорт даних із API у JSON)
#          .\scripts\backup.ps1 -WithDatabase          (додатково pg_dump через Docker Compose)
param(
    [string]$BaseUrl = "http://127.0.0.1:8080",
    [string]$OutDir = "backups",
    [switch]$WithDatabase
)

$ErrorActionPreference = "Stop"
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null
$ts = Get-Date -Format "yyyyMMdd_HHmmss"

$tournaments = @(Invoke-RestMethod "$BaseUrl/api/public/tournaments")
$standings = @{}
foreach ($t in $tournaments) {
    $standings["$($t.id)"] = @(Invoke-RestMethod "$BaseUrl/api/public/standings/$($t.id)")
}

$snapshot = @{
    exportedAt  = (Get-Date -Format "o")
    tournaments = $tournaments
    teams       = @(Invoke-RestMethod "$BaseUrl/api/public/teams")
    venues      = @(Invoke-RestMethod "$BaseUrl/api/public/venues")
    matches     = @(Invoke-RestMethod "$BaseUrl/api/public/matches")
    standings   = $standings
}
$jsonFile = Join-Path $OutDir "kyivunisport_backup_$ts.json"
$snapshot | ConvertTo-Json -Depth 8 | Out-File $jsonFile -Encoding utf8
Write-Host "JSON-копію збережено: $jsonFile"

if ($WithDatabase) {
    $sqlFile = Join-Path $OutDir "kyivunisport_db_$ts.sql"
    docker compose exec -T db pg_dump -U kyiviunisport kyiviunisport | Out-File $sqlFile -Encoding utf8
    Write-Host "Дамп бази збережено: $sqlFile"
}

# Зберігаємо копії за останні 30 днів
Get-ChildItem $OutDir -File | Where-Object { $_.LastWriteTime -lt (Get-Date).AddDays(-30) } | Remove-Item -Force
