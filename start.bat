
@echo off
setlocal

cd /d "%~dp0"

echo ==================================
echo       Kalenderanwendung
echo ==================================
echo.

REM Pruefen, ob Docker gestartet ist
docker info >nul 2>&1

if errorlevel 1 (
    echo FEHLER: Docker ist nicht gestartet!
    echo Bitte Docker Desktop oeffnen und erneut versuchen.
    pause
    exit /b 1
)

echo Starte Kalenderanwendung...
echo.

REM Kalenderanwendung starten
docker compose --profile cli run --build --rm cli

echo.
echo Kalenderanwendung wurde beendet.
echo Docker-Container werden heruntergefahren...
echo.

docker compose down

echo.
echo Auf Wiedersehen!
pause

endlocal
