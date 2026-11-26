# Kalenderanwendung

Die Kalenderanwendung ist ein Projekt, das im Rahmen des Moduls **Erweiterte Programmierung** an der Hochschule Weserbergland entwickelt wurde.

Mit dieser Anwendung kann der Endnutzer einen eigenen Kalender erstellen und verwalten. Dabei können Termine erstellt, bearbeitet und gelöscht werden. Die Kalendereinträge können in einer TUI (Text User Interface) angezeigt und als CSV-Datei exportiert werden.

Weitere Informationen zur Anwendung sowie zu den technischen Aspekten befinden sich im [Wiki](https://github.com/TheEgghead86/Kalenderanwendung/wiki).

## Voraussetzungen

Für die Nutzung der Anwendung werden folgende Komponenten benötigt:

- Docker muss auf dem Endgerät installiert sein.

## Start der Anwendung

1. Docker starten.
2. Terminal öffnen
3. Pfad zur Kalenderanwendung eingeben
```bash
cd pfadZurKalenderanwendung
```
4. Kalenderanwendung ausführen 


Für Windows nutzer:
```bash
./start.bat
```
Für Mac/Linux nutzer:
```bash
./start.sh
```

## Datenbank

Die Anwendung verwendet **PostgreSQL 15** als Datenbanksystem. Die Datenbank wird über Docker Compose bereitgestellt.

Es werden zwei Datenbanken verwendet:

| Datenbank | Verwendung |
|---|---|
| `KAW_APP` | Regulärer Anwendungsbetrieb |
| `KAW_TEST` | Automatisierte Tests |

Die Testdatenbank wird beim erstmaligen Initialisieren des PostgreSQL-Datenbankvolumes automatisch über ein SQL-Init-Skript erstellt.

## Export und Logs

### CSV-Export

Die Anwendung ermöglicht den Export von Kalendereinträgen als CSV-Datei.

Die Exportdateien werden im Ordner `export` auf dem Host-System gespeichert. Dies wird über ein Docker-Volume ermöglicht.

### Logs

Die Anwendungslogs werden in `logs/kalender-app.log` gespeichert. Auch dieser Ordner ist über ein Docker-Volume mit dem Host-System verbunden.

## Vorgaben für Entwickler

### Voraussetzungen

Für die Entwicklung werden folgende Komponenten benötigt:

- Java 25
- Maven
- Docker
- Eine IDE mit Java- und Maven-Unterstützung (empfohlen)

### Projekt klonen

```bash
git clone <REPOSITORY-URL>
cd Kalenderanwendung
```

### Datenbank starten

Vor dem Ausführen der Anwendung oder der Tests muss die PostgreSQL-Datenbank gestartet werden:

```bash
docker compose up -d postgres-db
```

Beim erstmaligen Initialisieren des Datenbankvolumes werden `KAW_APP` und `KAW_TEST` angelegt.

### Anwendung starten

Die CLI-Anwendung kann für die Entwicklung über Docker Compose gestartet werden:

```bash
docker compose --profile cli run --build --rm cli
```

### Tests ausführen

Die automatisierten Tests verwenden die separate PostgreSQL-Datenbank `KAW_TEST`.

Nach dem Starten der Datenbank können die Tests mit Maven ausgeführt werden:

```bash
mvn clean test
```

Die Testkonfiguration befindet sich unter:

```text
src/test/resources/application.properties
```

Für die Tests wird `spring.jpa.hibernate.ddl-auto=create-drop` verwendet. Dadurch werden die benötigten Tabellen für den Testlauf erstellt und nach dem Testlauf wieder entfernt.

### PMD prüfen

Lokal und in GitHub Actions wird dieselbe PMD-Konfiguration aus der `pom.xml` verwendet, einschließlich der Testquellen:

```bash
mvn --batch-mode --no-transfer-progress pmd:check
```

Dieser Check benötigt keine laufende Datenbank. Regelverstöße lassen den Check fehlschlagen. Die Berichte liegen unter `target/pmd.xml` und `target/reports/pmd.html` und werden in GitHub Actions als Artefakt `pmd-reports` bereitgestellt.

### Commits

Für Commit-Nachrichten werden **Conventional Commits** verwendet.

Format:

```text
<Typ>(<Optionaler Scope>): <Beschreibung>
```

Folgende Typen werden z.B. verwendet:

| Typ | Verwendung |
|---|---|
| `fix` | Fehlerbehebungen |
| `feat` | Neue Funktionen |
| `test` | Hinzufügen oder Anpassen von Tests |
| `refactor` | Umstrukturierung des Codes ohne Änderung der Funktionalität |
| `style` | Formatierungs- und Stiländerungen |

### Branches

- Für jede größere Aufgabe wird ein eigener Feature-Branch erstellt.
- Das Namensschema lautet: `feat/KAW-NUMMER`.
- Nach einem erfolgreichen Merge wird der entsprechende Feature-Branch vom Entwickler direkt gelöscht.

### KI Hinweis

Für die Entwicklung und Dokumentation der Kalenderanwendung wurde die künstliche Inteligenz ChatGPT von Open AI und Gemini von google angewendet. Alle Ergebnisse von der KI wurden von einen der Entwickler Felix und Nick bewertet, korrigiert und angewendet. Allerdings wurden auch die offiziellen Dokumentation wie von z.B. Docker für die bessere nachvolwlziehbarkeit angewendet.
