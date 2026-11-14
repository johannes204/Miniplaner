#!/usr/bin/env bash

set -e

# Bei einer Kopie auf den Desktop hier den Projektpfad eintragen, z. B.:
# MINIPLANER_DIR="/home/name/Miniplaner"
if [[ -z "${MINIPLANER_DIR:-}" ]]; then
    MINIPLANER_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
fi

bin_dir="$MINIPLANER_DIR/bin"

if ! command -v java >/dev/null 2>&1; then
    printf 'Fehler: Java wurde nicht gefunden. Bitte Java installieren und PATH pruefen.\n' >&2
    exit 1
fi

if ! command -v javac >/dev/null 2>&1; then
    printf 'Fehler: Der Java-Compiler wurde nicht gefunden. Bitte ein JDK installieren.\n' >&2
    exit 1
fi

if [[ ! -d "$bin_dir" ]]; then
    printf '"bin" wurde nicht gefunden. Kompiliere das Programm ...\n'
    mkdir -- "$bin_dir"
    javac -encoding UTF-8 -d "$bin_dir" "$MINIPLANER_DIR"/src/*.java
fi

data_dir="$bin_dir/Daten"
mkdir -p -- "$data_dir"
for settings_file in Minies.txt Ansicht.txt Einstellungen.txt Standardmessen.txt; do
    if [[ ! -e "$data_dir/$settings_file" ]]; then
        cp -- "$MINIPLANER_DIR/Daten-Vorlagen/$settings_file" "$data_dir/$settings_file"
    fi
done

cd "$bin_dir"
exec java Miniplaner
