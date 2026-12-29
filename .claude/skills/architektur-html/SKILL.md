---
name: architektur-html
description: Anleitung zum Erstellen und Aktualisieren der HTML-Architekturdokumentation (docs/index.html). Deckt alle sieben Architektenthemen ab, von Anforderungen über Architekturstile, verteilte Systeme, Betrieb und Sicherheit bis zu Bewertung und Führung.
---

# HTML-Architekturdokumentation

## Pflichtthemen

Jedes Thema braucht mindestens ein Kapitel. Das Kapitel trägt den Schlüssel im Attribut `data-thema`,
mehrere Schlüssel durch Leerzeichen getrennt: `<section id="betrieb" data-thema="betrieb">`.

| Schlüssel | Thema | Kapitel (`id`) |
|---|---|---|
| `anforderungen` | Anforderungen und Qualitätsmerkmale | `anforderungen`, `qualitaet` |
| `stil` | Architekturstile und Muster | `stil`, `module`, `entscheidungen` |
| `verteilt` | Verteilte Systeme und Daten | `ablaeufe`, `verteilt` |
| `betrieb` | Betrieb und Infrastruktur, DevOps und DevSecOps | `container`, `betrieb`, `devops` |
| `sicherheit` | Sicherheit | `sicherheit`, `devops` |
| `dokumentation` | Dokumentation und Bewertung | `kontext`, `entscheidungen`, `bewertung`, `risiken` |
| `fuehrung` | Kommunikation und Führung | `auftrag`, `fuehrung`, `praesentation` |

Den Mindestinhalt je Thema beschreibt [themen.md](themen.md), im Projekt unter
`.claude/skills/architektur-html/themen.md`. Lies die Datei vor jeder Änderung.
Das Kapitel `themen` am Anfang verlinkt alle sieben und muss zu den Kapiteln passen.

## Ablauf

1. Lies `themen.md` und `docs/index.html`. Stelle fest, was sich im Code geändert hat (`git diff`, falls vorhanden).
2. Vergleiche mit den Quellen:

   | Kapitel | Quelle im Projekt |
   |---|---|
   | `anforderungen` | Controller in `adapter`-Paketen |
   | `qualitaet`, `bewertung` | Tests unter `src/test` |
   | `container`, `betrieb` | `Dockerfile`, `compose.yml`, `application*.yml`, `build.gradle`, `.github/workflows/ci.yml` |
   | `devops` | `.github/`, `scripts/`, `.gitleaks.toml` |
   | `stil`, `module` | Pakete unter `src/main/java`, `ArchitekturTest` |
   | `ablaeufe`, `verteilt` | `KartenService`, `KontrollService`, Flyway-Migrationen |
   | `sicherheit` | `SicherheitsKonfiguration`, `SchluesselKonfiguration` |

3. Gehe alle sieben Themen durch und ergänze fehlenden Mindestinhalt. Ändere sonst nur Betroffenes.
4. Führe `./gradlew dokuPruefen` aus (Windows: `gradlew.bat dokuPruefen`) und behebe alle Meldungen.

## Handbuch zu DevOps und DevSecOps

`docs/devops-devsecops.html` ist ein Lernhandbuch. Aktualisiere es, wenn sich `.github/`, `scripts/`,
`Dockerfile` oder `compose.yml` ändern. Es behält Merksätze, Selbsttest und Glossar. Codeauszüge müssen
wörtlich zu den Dateien passen. Das Kapitel `devops` in `index.html` bleibt die kurze Fassung.

## Handbuch zum Zusammenspiel mit Claude

`docs/claude-zusammenspiel.html` beschreibt `CLAUDE.md`, Sub-Agents und Skills. Aktualisiere es, wenn sich
`CLAUDE.md` oder `.claude/` ändern. Neue Agents und Skills gehören in Tabelle und Ablaufbild.

## Regeln für den Inhalt

- Kein Lehrbuch: Jedes Thema wird am Szenario Bahnkarte erklärt, mit Entscheidung und Grund.
- Trenne sichtbar, was im Projekt vorhanden ist und was Zielbild ist.
- Erfinde keine Messwerte. Was nicht getestet ist, heißt „offen“. Erfundene Annahmen werden so benannt.
- Deutsch, Sie-Form, kurze Sätze. Fachbegriffe beim ersten Auftreten kurz erklären.

## Regeln für die Datei

- Eine Datei ohne externe Schriften, Skripte oder Bilder.
- Kapitel sind `<section id="...">` und stehen auch im `<nav>`.
- Diagramme sind Inline-SVG mit den vorhandenen Klassen: `sys` eigenes System, `kern` Kernmodul, `ext` fremdes System, `per` Person, `db` Datenbank. Text darf nicht über den Rand der Box laufen.
- Klassen, Methoden und Tests stehen in `<code>` und heißen genau wie im Code.
- Die Druckregeln (`@media print`) bleiben erhalten, die PDF hängt davon ab.

## Entscheidungen (ADR)

Neue ADRs bekommen die nächste freie Nummer. Aufbau als `<article class="adr" id="adr-NNN">`:
Status, Ausgangslage, Alternativen (mindestens zwei ernsthafte), Entscheidung, Gewinn, Preis (nie leer).

Angenommene ADRs werden nicht umgeschrieben. Ersetzt ein neues ein altes, bekommt das alte den Status
„ersetzt durch ADR-NNN“.
