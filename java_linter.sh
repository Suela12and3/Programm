#!/bin/bash

# Prüfen, ob genau ein Argument übergeben wurde
if [ "$#" -ne 1 ]; then
    echo "Verwendung: $0 <Pfad-zur-Java-Datei.java>"
    exit 1
fi

FILE="$1"

# Prüfen, ob die Datei existiert und eine .java-Datei ist
if [ ! -f "$FILE" ] || [[ "$FILE" != *.java ]]; then
    echo "Fehler: Bitte geben Sie eine gültige, existierende .java-Datei an."
    exit 1
fi

# Bereinigte Version der Datei für genauere Code-Analysen (entfernt einzeilige Kommentare & Strings)
CLEAN_CODE=$(sed -E 's/"([^"\\]|\\.)*"/""/g; s/\/\/.*//g' "$FILE")

# (I) Anzahl der Zeilen zählen
ZEILEN=$(wc -l < "$FILE" | tr -d ' ')

# (II) Anzahl der definierten Methoden zählen
METHODEN=$(echo "$CLEAN_CODE" | grep -E '^\s*(public|private|protected|static|final|abstract|synchronized|\s)*[a-zA-Z0-9_<>\[\]]+\s+[a-zA-Z0-9_]+\s*\([^;]*\)\s*\{' | grep -vE '\b(if|for|while|switch|catch)\b' | wc -l | tr -d ' ')

# (III) Vorkommen von System.out.println zählen
PRINTLN_COUNT=$(echo "$CLEAN_CODE" | grep -o 'System\.out\.println' | wc -l | tr -d ' ')

# (IV) Verstöße gegen Formatierungs-Richtlinie (2): Leerzeichen um Operatoren
VERSTOESSE=$(echo "$CLEAN_CODE" | grep -oE '([a-zA-Z0-9_)\]](\+=|-=|\*=|/=|%=|==|!=|<=|>=|&&|\|\||[-=+*/%<>]))|((\+=|-=|\*=|/=|%=|==|!=|<=|>=|&&|\|\||[-=+*/%<>])[a-zA-Z0-9_(\[])' | grep -vE '(\+\+|--|->)' | wc -l | tr -d ' ')


# Ausgabe der Ergebnisse
echo "Zeilen: $ZEILEN"
echo "Methoden: $METHODEN"
echo "System.out.println Vorkommen: $PRINTLN_COUNT"
echo "Verstöße gegen Formatierungsrichtlinie (2): $VERSTOESSE"
