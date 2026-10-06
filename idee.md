# Idee

## Use-Cases
1. Termin erstellen
2. Termin löschen
3. Termin anpassen

## Tabellen
- Termin 
- Nutzer
- Kalender
---
- Termin Restore Tabelle
---
## Zusatzinformationen
- bei UC-1 und UC-3 wird eine Prüfung stattfinden, ob ein Termin im Kalender für den jeweiligen User bereits "besetzt/belegt" ist; sollte dies der fall sein gibt es folgende Optionen: "behalten", "ersetzen", "verwerden"; beim Verwerfen findet ein Rollback statt: Cancel Terminerstellung und Termin nicht in Kalender.
- bei UC-1 und UC-3 wenn weitere Personen dem Termin hinzugefügt werden, und ein anderer Termin im selben Zeitraum ist, wird der "Termin-Owner" über einen Konflikt beim betroffenen User informiert. Optionen für den Termin-Owner: "Verwerfen", "betroffenen User entfernen", "behalten" (behalten = Termineintrag beim Konflikt User, dieser kann Termin manuell löschen)
- Wenn ein Termin gelöscht wird, wird der Termin in der Restore Tabelle gespeichert, damit. Auf Anfrage kann ein Rollback durchgeführt werden
