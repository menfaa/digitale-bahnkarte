# Digitale Bahnkarte

Übungsprojekt: Backend für eine digitale Rabattkarte, dazu eine Architekturdokumentation.
Auftraggeber, Zahlen und Preise sind erfunden.

**Zuerst lesen:** `docs/index.html` (Architektur) und `docs/devops-devsecops.html` (Handbuch zu DevOps und DevSecOps),
zur Arbeit mit Claude Code `docs/claude-zusammenspiel.html`. Alle im Browser öffnen oder als PDF im selben Ordner

## Starten mit Docker

Voraussetzung: Docker Desktop. Ein JDK ist nicht nötig.

```bash
docker compose up --build
```

Baut die Anwendung im Container, führt alle Tests aus und startet sie mit PostgreSQL
auf http://localhost:8080. Der erste Lauf dauert länger, weil alles heruntergeladen wird.
Eine Startseite gibt es nicht, nur die API und http://localhost:8080/actuator/health.

| Zweck | Befehl |
|---|---|
| Im Hintergrund starten | `docker compose up --build -d` |
| Zustand ansehen | `docker compose ps` |
| Ausgabe verfolgen | `docker compose logs -f app` |
| Beenden, Daten behalten | `docker compose down` |
| Beenden und Daten löschen | `docker compose down -v` |

## Starten ohne Docker

Voraussetzung: JDK 21. Gradle lädt der mitgelieferte Wrapper selbst herunter.
Unter Windows `gradlew.bat` statt `./gradlew` verwenden.

```bash
./gradlew build     # Tests einschließlich Architekturregeln
./gradlew bootRun   # startet mit H2 im Arbeitsspeicher auf Port 8080
```

Anwendung über Gradle, Datenbank im Container:

```bash
docker compose up -d postgres
./gradlew bootRun --args='--spring.profiles.active=postgres'
```

## Ausprobieren (Bash)

Demo-Benutzer: `anna`, `ben`, `service`, `zugpersonal`, Passwort jeweils `demo`.

```bash
# 1. Karte bestellen, die Kartennummer aus der Antwort merken
curl -u anna:demo -H "Content-Type: application/json" \
  -H "Idempotency-Key: $(uuidgen)" http://localhost:8080/api/karten \
  -d "{\"inhaber\":\"Anna Beispiel\",\"email\":\"anna@example.org\",\"typ\":\"BASIS_25\",\"gueltigAb\":\"$(date +%F)\",\"zahlungstoken\":\"tok_ok\"}"

NR=RB-...   # hier einsetzen

# 2. Kontrollcode als Text und als QR-Bild
curl -u anna:demo http://localhost:8080/api/karten/$NR/kontrollcode
curl -u anna:demo -o code.png http://localhost:8080/api/karten/$NR/kontrollcode.png

# 3. Kontrollieren
curl -u zugpersonal:demo -H "Content-Type: application/json" \
  http://localhost:8080/api/kontrolle -d '{"code":"..."}'

# 4. Sperren und erneut kontrollieren
curl -u service:demo -X POST http://localhost:8080/api/karten/$NR/sperrung
```

Mit `tok_abgelehnt` wird die Zahlung abgelehnt, mit `tok_timeout` ist der Zahlungsdienst nicht erreichbar.

## Aufbau

| Paket | Aufgabe |
|---|---|
| `karte` | Bestellung, Status, Sperrung |
| `kontrolle` | Signierter Code, Prüfung, Sperrliste |
| `zahlung` | Simulierter Zahlungsdienst |
| `benachrichtigung` | Reagiert auf aktivierte Karten |
| `konfiguration` | Verbindet den Kern mit Spring, Sicherheit, Fehlerformat |

Das Profil `prod` startet absichtlich nicht, solange Zahlungsdienst und Anmeldedienst fehlen (Risiko R4).

## CI/CD mit GitHub Actions

`.github/workflows/ci.yml` läuft bei jedem Pull Request und bei jedem Push auf `main`:

1. **Tests und Architekturregeln:** Gradle-Build, dazu der Vergleich von Dokumentation und Code
2. **PDF erzeugen:** Dokumentation als Download am Lauf
3. **Container:** startet Anwendung und PostgreSQL, führt `scripts/rauchtest.sh` aus und sucht
   im Image nach bekannten Sicherheitslücken.
   Auf `main` wird das geprüfte Image danach nach `ghcr.io` geladen.

`.github/workflows/sicherheit.yml` sucht zusätzlich nach Passwörtern im Repository (Gitleaks) und nach
Schwachstellen im Code (CodeQL, nur bei öffentlichen Repositories). Beide Workflows laufen auch jeden Montag.

Eigene Zugangsdaten sind nicht nötig. Es gibt keine automatische Auslieferung auf einen Server.
`.github/dependabot.yml` schlägt wöchentlich Aktualisierungen vor.

Zum Einrichten auf GitHub ein leeres Repository anlegen, dann im Projektordner:

```bash
git init -b main
git add .
git commit -m "Digitale Bahnkarte"
git remote add origin https://github.com/BENUTZER/digitale-bahnkarte.git
git push -u origin main
```

## Dokumentation erzeugen

```bash
./gradlew dokuPruefen   # vergleicht die HTML-Dateien mit dem Code
./gradlew dokuPdf       # erzeugt die PDFs mit Edge oder Chrome
```

Mit Claude Code im Projektordner genügt: „Aktualisiere die Dokumentation“. Die `CLAUDE.md` legt fest,
dass zuerst der Sub-Agent `doku-html` und danach `doku-pdf` läuft.

```
CLAUDE.md                               Regeln für das ganze Projekt
.claude/agents/doku-html.md             Sub-Agent für HTML
.claude/agents/doku-pdf.md              Sub-Agent für PDF
.claude/skills/architektur-html/        Skill von doku-html
.claude/skills/architektur-pdf/         Skill von doku-pdf
```
