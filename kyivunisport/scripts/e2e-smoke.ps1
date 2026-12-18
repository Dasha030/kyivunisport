<#
  Наскрізний сценарій для Windows PowerShell (працює у версіях 5.1 і 7).
  Запуск (бекенд має працювати):
      .\scripts\e2e-smoke.ps1
      .\scripts\e2e-smoke.ps1 -Base "http://127.0.0.1:8080" -AdminPassword "admin12345"
  Якщо виконання скриптів заборонено:
      powershell -ExecutionPolicy Bypass -File .\scripts\e2e-smoke.ps1
  Чому не bash: у Windows curl.exe передає кирилицю в аргументах у ANSI-кодуванні, сервер не може прочитати
  такий JSON. Тут тіло запиту явно кодується в UTF-8, тому проблеми немає.
#>
param(
    [string]$Base = "http://127.0.0.1:8080",
    [string]$AdminEmail = "admin@kyivunisport.local",
    [string]$AdminPassword = "admin12345"
)

$ErrorActionPreference = "Stop"
$S = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$Tmp = Join-Path ([IO.Path]::GetTempPath()) "kus-$S"
New-Item -ItemType Directory -Force -Path $Tmp | Out-Null
$MedFile = Join-Path $Tmp "med.pdf"
[IO.File]::WriteAllText($MedFile, "%PDF-1.4`n%test`n")

function Invoke-Api {
    param([string]$Method, [string]$Path, $Body = $null, [string]$Token = "")
    $headers = @{}
    if ($Token) { $headers["Authorization"] = "Bearer $Token" }
    $req = @{ Uri = "$Base$Path"; Method = $Method; Headers = $headers; UseBasicParsing = $true }
    if ($null -ne $Body) {
        $json = $Body | ConvertTo-Json -Depth 6 -Compress
        $req["ContentType"] = "application/json; charset=utf-8"
        $req["Body"] = [Text.Encoding]::UTF8.GetBytes($json)
    }
    try {
        return Invoke-RestMethod @req
    } catch {
        $status = 0
        if ($_.Exception.Response) { $status = [int]$_.Exception.Response.StatusCode }
        $detail = ""
        if ($_.ErrorDetails -and $_.ErrorDetails.Message) { $detail = $_.ErrorDetails.Message }
        throw "ПОМИЛКА $Method $Path -> HTTP $status $detail"
    }
}

function Get-ApiStatus {
    param([string]$Method, [string]$Path, $Body = $null, [string]$Token = "")
    try {
        Invoke-Api -Method $Method -Path $Path -Body $Body -Token $Token | Out-Null
        return 200
    } catch {
        if ($_.Exception.Message -match "HTTP (\d+)") { return [int]$Matches[1] }
        throw
    }
}

function Send-Document {
    param([string]$Token, $PlayerId)
    $out = & curl.exe -sS -f -X POST -H "Authorization: Bearer $Token" -F "medicalCertificate=@$MedFile;type=application/pdf" "$Base/api/players/$PlayerId/documents" 2>&1
    if ($LASTEXITCODE -ne 0) { throw "ПОМИЛКА завантаження документа гравця ${PlayerId}: $out" }
}

function Get-Token {
    param([string]$Email, [string]$Password)
    return (Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ email = $Email; password = $Password }).token
}

function New-ApprovedTeam {
    param([string]$Name, [string]$University)
    $team = Invoke-Api -Method POST -Path "/api/teams" -Body @{ name = $Name; university = $University; coachName = "Coach" } -Token $Coach
    for ($n = 1; $n -le 8; $n++) {
        $player = Invoke-Api -Method POST -Path "/api/teams/$($team.id)/players" -Token $Coach -Body @{
            fullName = "$Name player $n"; faculty = "FIOT"; studentCardNo = "$S-$($team.id)-$n"
            shirtNumber = $n; playingPosition = "Outside hitter"
        }
        Send-Document -Token $Coach -PlayerId $player.id
        Invoke-Api -Method POST -Path "/api/players/$($player.id)/medical-clearance" -Token $Admin | Out-Null
    }
    $app = Invoke-Api -Method POST -Path "/api/applications" -Token $Coach -Body @{ teamId = $team.id; tournamentId = $TournamentId }
    Invoke-Api -Method POST -Path "/api/applications/$($app.id)/submit" -Token $Coach | Out-Null
    Invoke-Api -Method POST -Path "/api/applications/$($app.id)/approve" -Token $Admin | Out-Null
    return $team.id
}

Write-Host "1. Вхід організатора"
$Admin = Get-Token -Email $AdminEmail -Password $AdminPassword

Write-Host "2. Реєстрація тренера й судді"
Invoke-Api -Method POST -Path "/api/users" -Token $Admin -Body @{ email = "coach$S@test.local"; password = "password123"; role = "COACH" } | Out-Null
Invoke-Api -Method POST -Path "/api/users" -Token $Admin -Body @{ email = "ref$S@test.local"; password = "password123"; role = "REFEREE" } | Out-Null
$Coach = Get-Token -Email "coach$S@test.local" -Password "password123"
$Ref = Get-Token -Email "ref$S@test.local" -Password "password123"

Write-Host "3. Турнір і зал"
$tournament = Invoke-Api -Method POST -Path "/api/tournaments" -Token $Admin -Body @{
    name = "Universiada smoke $S"; sport = "Volleyball"; startDate = "2027-03-01"; endDate = "2027-03-31" }
$TournamentId = $tournament.id
$venue = Invoke-Api -Method POST -Path "/api/venues" -Token $Admin -Body @{ name = "Smoke Sports Hall $S"; address = "Kyiv" }

Write-Host "4. Команди, гравці, допуск, заявки (це займе до хвилини)"
$teamA = New-ApprovedTeam -Name "KPI-$S" -University "KPI"
$teamB = New-ApprovedTeam -Name "KNU-$S" -University "KNU"

Write-Host "5. Розклад"
$match = Invoke-Api -Method POST -Path "/api/matches" -Token $Admin -Body @{
    tournamentId = $TournamentId; stage = "GROUP"; homeTeamId = $teamA; awayTeamId = $teamB
    venueId = $venue.id; startsAt = "2027-03-10T10:00:00" }
$conflict = Get-ApiStatus -Method POST -Path "/api/matches" -Token $Admin -Body @{
    tournamentId = $TournamentId; stage = "GROUP"; homeTeamId = $teamB; awayTeamId = $teamA
    venueId = $venue.id; startsAt = "2027-03-10T11:00:00" }
if ($conflict -ne 409) { throw "Очікували 409 (зал зайнятий), отримали $conflict" }
Write-Host "   конфлікт залу виявлено (409) ✔"

Write-Host "6. Протокол 3:1 і затвердження"
foreach ($set in @(@(25, 20), @(25, 22), @(18, 25), @(25, 19))) {
    Invoke-Api -Method POST -Path "/api/matches/$($match.id)/sets" -Token $Ref -Body @{ homePoints = $set[0]; awayPoints = $set[1] } | Out-Null
}
Invoke-Api -Method POST -Path "/api/matches/$($match.id)/protocol/approve" -Token $Ref | Out-Null
$locked = Get-ApiStatus -Method POST -Path "/api/matches/$($match.id)/sets" -Token $Ref -Body @{ homePoints = 25; awayPoints = 10 }
if ($locked -ne 409) { throw "Очікували 409 (протокол заблоковано), отримали $locked" }
Write-Host "   протокол заблоковано (409) ✔"

Write-Host "7. Турнірна таблиця (публічно, без токена)"
$table = @(Invoke-RestMethod -Uri "$Base/api/public/standings/$TournamentId" -UseBasicParsing)
$table | ForEach-Object { Write-Host ("   {0}: {1} очок" -f $_.teamName, $_.points) }
if ($table[0].points -ne 3) { throw "Очікували 3 очки переможцю, отримали $($table[0].points)" }
Write-Host "   3 очки переможцю ✔"

Write-Host "8. Експорт PDF"
$pdfFile = Join-Path $Tmp "standings.pdf"
Invoke-WebRequest -Uri "$Base/api/public/reports/standings/$TournamentId" -OutFile $pdfFile -UseBasicParsing
$head = [Text.Encoding]::ASCII.GetString([IO.File]::ReadAllBytes($pdfFile), 0, 4)
if ($head -ne "%PDF") { throw "Файл не є PDF" }
Write-Host "   PDF сформовано ✔ ($pdfFile)"

Write-Host "9. Додатковий матч без протоколу (для демонстрації екрана судді в інтерфейсі)"
$free = Invoke-Api -Method POST -Path "/api/matches" -Token $Admin -Body @{
    tournamentId = $TournamentId; stage = "GROUP"; homeTeamId = $teamB; awayTeamId = $teamA
    venueId = $venue.id; startsAt = "2027-03-12T10:00:00" }

Write-Host ""
Write-Host "ГОТОВО: наскрізний сценарій пройдено"
Write-Host "Турнір: $TournamentId | матч із затвердженим протоколом: $($match.id) | вільний матч для екрана судді: $($free.id)"
Write-Host "Суддя для входу в інтерфейс: ref$S@test.local / password123"
Write-Host "Тренер: coach$S@test.local / password123"
