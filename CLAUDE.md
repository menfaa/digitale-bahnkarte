# Digitale Bahnkarte

Übungsprojekt für Softwarearchitektur: Backend für eine digitale Rabattkarte mit Offline-Kontrolle.
Auftraggeber, Zahlen und Preise sind erfunden. Code, Kommentare und Dokumentation sind deutsch.

## Technik

- Java 21, Spring Boot 4.1, **Gradle** (Groovy-DSL, nur über den Wrapper). Kein Maven, keine `pom.xml`.
- H2 im Arbeitsspeicher als Standard, PostgreSQL über `compose.yml` und Profil `postgres`
- GitHub Actions (`.github/workflows/ci.yml`) prüft jeden Pull Request. Ändert sich die API, `scripts/rauchtest.sh` anpassen.
- `Dockerfile` baut und testet die Anwendung, `compose.yml` startet sie zusammen mit PostgreSQL

## Befehle

Unter Windows `gradlew.bat` statt `./gradlew`.

| Zweck | Befehl |
|---|---|
| Alles mit Docker bauen, testen und starten | `docker compose up --build` |
| Bauen und alle Tests | `./gradlew build` |
| Starten (Port 8080) | `./gradlew bootRun` |
| Dokumentation gegen den Code prüfen | `./gradlew dokuPruefen` |
| PDF aus dem HTML erzeugen | `./gradlew dokuPdf` |

## Architekturregeln

`ArchitekturTest` prüft sie bei jedem Build. Regeln nie lockern, um einen Build zu retten.

- `domain` und `application` kennen weder Spring noch Jakarta noch Hibernate.
- `domain` kennt `application` nicht, beide kennen keine Adapter.
- Keine Zyklen zwischen Modulen. `karte` kennt kein anderes Modul.
- Der Kern wird nur in `konfiguration` mit Spring verbunden.
- Schemaänderungen nur als neue Flyway-Migration. Bestehende Migrationen nicht ändern.
- Personendaten nicht loggen, nur die Kartennummer.

Eine Änderung mit weitreichenden Folgen braucht ein neues ADR in der Dokumentation.

## Sicherheit in der Pipeline

- Actions nur mit vollständigem Commit-Hash einbinden, die Version steht als Kommentar dahinter.
- Prüfwerkzeuge nur über `scripts/werkzeug-laden.sh` laden, mit fester Version und Prüfsumme.
- Jeder Job bekommt nur die Rechte, die er braucht.
- Keine Prüfung abschalten, um einen Lauf zu retten. Ausnahmen begründen und mit Ablaufdatum versehen.

## Dokumentation

Die HTML-Dateien sind die einzige Quelle. Die PDFs werden daraus erzeugt und nie von Hand bearbeitet.

| Quelle | PDF | Inhalt |
|---|---|---|
| `docs/index.html` | `docs/Architekturdokumentation.pdf` | Architektur mit allen sieben Themen |
| `docs/devops-devsecops.html` | `docs/DevOps-DevSecOps-Handbuch.pdf` | Lernhandbuch zu DevOps und DevSecOps |
| `docs/claude-zusammenspiel.html` | `docs/Claude-Zusammenspiel.pdf` | Wie CLAUDE.md, Sub-Agents und Skills zusammenspielen |

| Sub-Agent | Aufgabe | Skill |
|---|---|---|
| `doku-html` | Hält die drei HTML-Dateien passend zum Code | `architektur-html` |
| `doku-pdf` | Erzeugt und prüft die drei PDFs | `architektur-pdf` |

Die Dokumentation deckt immer diese sieben Themen ab. Beide Skills prüfen sie, `dokuPruefen` bricht ab,
wenn eines fehlt:

1. Anforderungen und Qualitätsmerkmale
2. Architekturstile und Muster
3. Verteilte Systeme und Daten
4. Betrieb und Infrastruktur, einschließlich DevOps und DevSecOps
5. Sicherheit
6. Dokumentation und Bewertung
7. Kommunikation und Führung

Bei „Dokumentation generieren“ oder „aktualisieren“:

1. Zuerst `doku-html` starten und sein Ergebnis abwarten.
2. Nur wenn `dokuPruefen` erfolgreich war, `doku-pdf` starten.

Nie parallel, denn die PDF entsteht aus dem HTML.
