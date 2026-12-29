#!/usr/bin/env bash
# Prüft die laufende Anwendung von außen: bestellen, vorzeigen, kontrollieren, sperren.
# Aufruf: bash scripts/rauchtest.sh [Adresse]     Benötigt curl und jq.
set -euo pipefail

basis="${1:-http://localhost:8080}"
heute="$(TZ=Europe/Berlin date +%F)"
schluessel="$(cat /proc/sys/kernel/random/uuid)"

anfrage() {
  local benutzer="$1"
  shift
  curl --silent --show-error --fail-with-body --max-time 10 \
    --user "$benutzer:demo" --header 'Content-Type: application/json' "$@"
}

erwarte() {
  if [[ "$2" != "$3" ]]; then
    echo "FEHLER $1: erwartet $2, war $3" >&2
    exit 1
  fi
  echo "ok     $1"
}

bestellung="$(jq -n --arg ab "$heute" '{inhaber: "Anna Beispiel", email: "anna@example.org",
  typ: "BASIS_25", gueltigAb: $ab, zahlungstoken: "tok_ok"}')"

karte="$(anfrage anna --header "Idempotency-Key: $schluessel" --data "$bestellung" "$basis/api/karten")"
nummer="$(jq -r .kartennummer <<<"$karte")"
erwarte 'Karte ist aktiv' AKTIV "$(jq -r .status <<<"$karte")"

nochmal="$(anfrage anna --header "Idempotency-Key: $schluessel" --data "$bestellung" "$basis/api/karten")"
erwarte 'Wiederholung liefert dieselbe Karte' "$nummer" "$(jq -r .kartennummer <<<"$nochmal")"

code="$(anfrage anna "$basis/api/karten/$nummer/kontrollcode" | jq '{code}')"
erwarte 'Kontrolle meldet gültig' GUELTIG \
  "$(anfrage zugpersonal --data "$code" "$basis/api/kontrolle" | jq -r .urteil)"

fremd="$(curl --silent --output /dev/null --write-out '%{http_code}' --user ben:demo "$basis/api/karten/$nummer")"
erwarte 'Fremde Karte ist nicht sichtbar' 404 "$fremd"

anfrage service --request POST "$basis/api/karten/$nummer/sperrung" >/dev/null
erwarte 'Kontrolle meldet gesperrt' GESPERRT \
  "$(anfrage zugpersonal --data "$code" "$basis/api/kontrolle" | jq -r .urteil)"

echo 'Rauchtest bestanden.'
