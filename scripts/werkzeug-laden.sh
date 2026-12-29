#!/usr/bin/env bash
# Lädt ein Prüfwerkzeug in fester Version und vergleicht die Prüfsumme, bevor es ausgeführt wird.
# Aufruf: bash scripts/werkzeug-laden.sh gitleaks|grype|syft     Ergebnis: .werkzeuge/<name>
# Neue Version: Nummer und Prüfsumme aus der Datei checksums.txt der Veröffentlichung eintragen.
set -euo pipefail

case "${1:-}" in
  gitleaks)
    adresse=https://github.com/gitleaks/gitleaks/releases/download/v8.30.1/gitleaks_8.30.1_linux_x64.tar.gz
    pruefsumme=551f6fc83ea457d62a0d98237cbad105af8d557003051f41f3e7ca7b3f2470eb ;;
  grype)
    adresse=https://github.com/anchore/grype/releases/download/v0.124.0/grype_0.124.0_linux_amd64.tar.gz
    pruefsumme=eac3d7bfde660dcf286c32da3e470e1dd957fe5fe31bf4b32967587b35fb28fe ;;
  syft)
    adresse=https://github.com/anchore/syft/releases/download/v1.58.0/syft_1.58.0_linux_amd64.tar.gz
    pruefsumme=8bf6b1b9f1cd0b9eaca595f8f4b45f5d2815850a5b0f78d31fac0023772d24e8 ;;
  *)
    echo 'Aufruf: werkzeug-laden.sh gitleaks|grype|syft' >&2
    exit 2 ;;
esac

archiv="$(mktemp)"
trap 'rm -f "$archiv"' EXIT
curl --silent --show-error --fail --location --output "$archiv" "$adresse"
echo "$pruefsumme  $archiv" | sha256sum --check --quiet
mkdir -p .werkzeuge
tar -xzf "$archiv" -C .werkzeuge "$1"
echo "$1 geladen und geprüft"
