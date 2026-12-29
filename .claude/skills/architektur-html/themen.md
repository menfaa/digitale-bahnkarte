# Mindestinhalt je Thema

## 1. Anforderungen und Qualitätsmerkmale (`anforderungen`)

- Funktionen mit Verweis auf die Schnittstelle, dazu eine Abgrenzung: Was gehört nicht dazu?
- Randbedingungen: Team, Zeit, Recht, Mengen
- Qualitätsziele für Performance, Skalierbarkeit, Verfügbarkeit, Sicherheit und Wartbarkeit
- Jedes Ziel mit Situation, Messwert und Nachweis, in der Reihenfolge der Priorität
- Mindestens ein Zielkonflikt mit Entscheidung des Kunden

## 2. Architekturstile und Muster (`stil`)

- Vergleich von mindestens drei Stilen anhand der Projektziele
- Gewählter Stil mit Grund und Zeitpunkt für eine Neubewertung
- Fachliche Grenzen (Bounded Contexts) und ihre Module
- Verwendete Muster mit Klasse und Zweck

## 3. Verteilte Systeme und Daten (`verteilt`)

- Synchrone und asynchrone Verbindungen mit Begründung
- Konsistenz oder Verfügbarkeit bei Netzausfall (CAP), je Anwendungsfall
- Idempotenz und Umgang mit Transaktionen über Systemgrenzen (Saga)
- Datenbankwahl, Caching, Replikation, Partitionierung, auch wenn die Antwort „nicht nötig“ lautet

## 4. Betrieb und Infrastruktur (`betrieb`)

- Container, Plattform, CI/CD, Infrastructure as Code: heute und Zielbild
- Logging, Metriken, Tracing und wenige sinnvolle Alarme
- Ausfälle mit Auswirkung und Reaktion
- Auslieferung ohne Unterbrechung, auch für Schemaänderungen

### DevOps und DevSecOps (Kapitel `devops`)

- Zusammenarbeit von Entwicklung und Betrieb: Wer ist wofür verantwortlich?
- Die vier DORA-Kennzahlen mit Zielwerten
- Sicherheitsprüfungen je Phase, mit Werkzeug und Folge eines Fundes
- Schutz der Pipeline selbst: feste Versionen, Prüfsummen, geringe Rechte
- Umgang mit gefundenen Lücken: Fristen und Ausnahmen

## 5. Sicherheit (`sicherheit`)

- Bedrohungsmodell nach STRIDE, offene Punkte ausdrücklich benannt
- Anmeldung und Rechte: OAuth 2.0, OpenID Connect, Rollen
- Umgang mit Geheimnissen
- Datenschutz: Datensparsamkeit, Löschung, Protokolle

## 6. Dokumentation und Bewertung (`dokumentation`)

- C4-Diagramme für Kontext, Container und Module
- Bezug zu arc42
- ADRs mit Alternativen und Preis
- Bewertung nach ATAM: Wichtigkeit, Schwierigkeit, Urteil, empfindliche Punkte, Zielkonflikte
- Risikoliste mit nächstem Schritt

## 7. Kommunikation und Führung (`fuehrung`)

- Beteiligte, ihre Interessen und die passende Ansprache
- Ablauf eines Workshops
- Umgang mit Widerspruch und Begleitung der Entwickler
- Kosten und Nutzen als nachvollziehbare Rechnung
- Kurzfassung für die Geschäftsführung und typische Rückfragen
