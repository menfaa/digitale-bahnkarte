---
name: architektur-pdf
description: Anleitung zum Erzeugen und Prüfen der PDF-Fassung der Architekturdokumentation aus docs/index.html mit dem Gradle-Task dokuPdf. Prüft, ob alle sieben Architektenthemen vollständig und lesbar enthalten sind.
---

# PDF-Architekturdokumentation

## Ablauf

1. Führe `./gradlew dokuPdf` aus (Windows: `gradlew.bat dokuPdf`). Der Task prüft zuerst das HTML und druckt es dann mit Edge oder Chrome ohne Fenster nach `docs/Architekturdokumentation.pdf`,
   `docs/DevOps-DevSecOps-Handbuch.pdf` und `docs/Claude-Zusammenspiel.pdf`.
2. Öffne alle drei PDFs mit Read, höchstens 20 Seiten je Aufruf, und sieh dir jede Seite an.
3. Gehe beide Prüflisten durch.

## Prüfliste Inhalt

In den beiden Handbüchern müssen alle Merksätze, der Selbsttest mit sichtbaren Antworten und im DevOps-Handbuch das Glossar enthalten sein.

Für die Architekturdokumentation gilt: Jedes Thema muss in der PDF selbst zu sehen sein, nicht nur im HTML:

| Thema | Daran erkennbar |
|---|---|
| Anforderungen und Qualitätsmerkmale | Tabelle der Funktionen, Tabelle der Qualitätsziele mit Messwerten |
| Architekturstile und Muster | Stilvergleich, Tabelle der Muster, Moduldiagramm |
| Verteilte Systeme und Daten | beide Ablaufdiagramme, Tabelle zu Konsistenz und Verfügbarkeit |
| Betrieb und Infrastruktur | Containerdiagramm, Tabelle „Heute“ und „Zielbild“, Ausfälle |
| DevOps und DevSecOps | Kennzahlen, Diagramm und Tabelle der Sicherheitsprüfungen, Fristen für Lücken |
| Sicherheit | STRIDE-Tabelle, Rollen, Datenschutz |
| Dokumentation und Bewertung | Kontextdiagramm, alle ADRs, ATAM-Tabelle, Risiken |
| Kommunikation und Führung | Kundengespräch, Beteiligte, Workshop, Kostenrechnung, Rückfragen |

Fehlt etwas, melde es für `doku-html`. Ergänze nichts selbst.

## Prüfliste Darstellung

- Diagramme und Tabellen sind vollständig und nicht abgeschnitten.
- Aufklappbare Fragen sind geöffnet.
- Keine Überschrift steht allein am Seitenende.
- Umlaute stimmen.

## Fehler

- **„Kein Browser gefunden“:** Umgebungsvariable `CHROME_PATH` auf Chrome, Edge oder Chromium setzen.
- **`dokuPruefen` schlägt fehl:** Das HTML passt nicht zum Code oder ein Pflichtthema fehlt. Nicht umgehen, sondern melden.
- **Darstellungsfehler:** Ursache ist der Abschnitt `@media print` im HTML. Melden, nicht selbst ändern.
