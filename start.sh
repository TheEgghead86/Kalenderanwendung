
#!/bin/bash

# Ins Projektverzeichnis wechseln
cd "$(dirname "$0")" || exit 1

echo "=================================="
echo "     Kalenderanwendung"
echo "=================================="
echo ""

# Docker muss laufen
if ! docker info >/dev/null 2>&1; then
    echo "Fehler: Docker ist nicht gestartet!"
    echo "Bitte Docker Desktop öffnen und erneut versuchen."
    exit 1
fi

# Anwendung starten
docker compose --profile cli run --build --rm cli

# Docker-Container herunterfahren
echo ""
echo "Kalenderanwendung wurde beendet."
echo "Docker-Container werden heruntergefahren..."

docker compose down

echo "Auf Wiedersehen!"
