
$ErrorActionPreference = 'Stop'

$postgresUser = if ($env:POSTGRES_USER) { $env:POSTGRES_USER } else { 'kalenderMaster' }
$postgresDb = if ($env:POSTGRES_DB) { $env:POSTGRES_DB } else { 'KAW_APP' }
$testDatabase = if ($env:TEST_DATABASE) { $env:TEST_DATABASE } else { 'KAW_TEST' }

Write-Host 'Warte auf PostgreSQL...'

$ready = $false

for ($attempt = 0; $attempt -lt 120; $attempt++) {
    & docker compose exec -T postgres-db pg_isready -U $postgresUser -d $postgresDb *> $null

    if ($LASTEXITCODE -eq 0) {
        $ready = $true
        break
    }

    Start-Sleep -Seconds 1
}

if (-not $ready) {
    throw 'PostgreSQL wurde innerhalb von 120 Sekunden nicht bereit.'
}

Write-Host "Prüfe, ob die Datenbank '$testDatabase' existiert..."

$query = "SELECT 1 FROM pg_database WHERE datname = '$testDatabase'"

$result = & docker compose exec -T postgres-db psql -U $postgresUser -d $postgresDb -tAc $query

if ($LASTEXITCODE -ne 0) {
    throw 'Die Existenz der Testdatenbank konnte nicht geprüft werden.'
}

if (($result -join '').Trim() -ne '1') {
    Write-Host "Erstelle Testdatenbank '$testDatabase'..."

    & docker compose exec -T postgres-db createdb -U $postgresUser $testDatabase

    if ($LASTEXITCODE -ne 0) {
        throw "Die Testdatenbank '$testDatabase' konnte nicht erstellt werden."
    }
}
else {
    Write-Host "Die Testdatenbank '$testDatabase' existiert bereits."
}
