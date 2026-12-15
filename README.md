#!/bin/bash
# Zeigt an, dass der darauffolgende Code eine Bash-Datei ist 

# Prüfen, ob genau ein Argument übergeben wurde
# "$#": Zählt, wie viele Argumente hinter dem Skriptnamen übergeben wurden
# -ne 1: Steht für ungleich 1. Wenn also 0 Dateien oder 2 Dateien übergeben wurden, greift der Fehler
# $0: Steht immer für den Namen des Skripts selbst (also ./java_linter.sh)
# exit 1: Beendet das Skript sofort und meldet dem System „Abbruch wegen Fehler“
if [ "$#" -ne 1 ]; then
    echo "Verwendung: $0 <Pfad-zur-Java-Datei.java>"
    exit 1
fi

# Ein Platzhalter, um sich den Namen für die Java-Datei zu sparen, diese aber trotzdem zu nutzen für den Testlauf 
FILE="$1"

# Prüfen, ob die Datei existiert und eine .java-Datei ist
# [ ! -f "$FILE" ]: Prüft, ob die Datei NICHT existiert
# [[ "$FILE" != *.java ]]: Prüft die Dateiendung (!= heißt ungleich, *.java = Datei muss mit .java aufhören, darf aber beliebig viele Zeichen davor haben)
# ||: Logisches Oder. Es muss also nur eine der beiden Fehler-Bedingungen zutreffen
# echo ... Gibt die Fehlermeldung im Terminal aus 
# exit 1: Das Programm wird sofort beendet
if [ ! -f "$FILE" ] || [[ "$FILE" != *.java ]]; then
    echo "Fehler: Bitte geben Sie eine gültige, existierende .java-Datei an."
    exit 1
fi

# Bereinigte Version der Datei für genauere Code-Analysen (entfernt einzeilige Kommentare & Strings)
# CLEAN_CODE=$( ... ): Alles, was innerhalb der Klammern $( ... ) berechnet und ausgegeben wird, wird in die neue Variable CLEAN_CODE gespeichert
# sed -E: Startet den Stream Editor mit weiteren Suchmustern. Er verändert die Datei nicht, sondern liest nur den Text aus 
# '...': In diesen einfachen Anführungszeichen stehen die zwei Such-und-Ersetz-Regeln, getrennt durch ein Semikolon ;
#   s/"([^"\\]|\\.)*"/""/g -> Ersetzt alle Strings durch leere Anführungszeichen ("")
#   s/\/\/.*//g            -> Löscht alle Kommentare ab // bis zum Zeilenende komplett weg
# "$FILE": Gibt an, welche Datei bearbeitet werden soll
CLEAN_CODE=$(sed -E 's/"([^"\\]|\\.)*"/""/g; s/\/\/.*//g' "$FILE")

# (I) Anzahl der Zeilen zählen
# wc -l < "$FILE": Durch wc -l werden die Zeilenumbrüche (\n) gelesen und das < sorgt dafür, dass nur die reine Zahl geprintet wird
# tr -d ' ': Löscht vorangestellte Leerzeichen vor der Zahl (wichtig auf dem Mac)
ZEILEN=$(wc -l < "$FILE" | tr -d ' ')

# (II) Anzahl der definierten Methoden zählen
# echo "$CLEAN_CODE": Gibt den Text aus der Variable CLEAN_CODE aus, damit das nächste Werkzeug ihn Zeile für Zeile durchsuchen kann
# grep -E '...': Sucht nach Methodenmustern wie:
#   ^\s*                                  -> Am Anfang der Zeile (^) dürfen beliebig viele Leerzeichen oder Tabs (\s*) stehen.
#   (public|private|...|synchronized|\s)* -> Danach können null oder mehr Schlüsselwörter (Modifier) wie public oder static folgen
#   [a-zA-Z0-9_<>\[\]]+\s+                -> Danach muss der Rückgabetyp stehen (z. B. void, int, String[] oder List<String>), gefolgt von mindestens einem Leerzeichen (\s+)
#   [a-zA-Z0-9_]+\s*                      -> Danach folgt der Methodenname, optional gefolgt von Leerzeichen
#   \([^;]*\)\s*\{                        -> Danach kommen die runden Klammern (...) für die Parameter (darin darf kein Semikolon ; stehen, damit keine for-Schleife wie for(int i=0; ...) erwischt wird) und ganz am Ende die öffnende geschweifte Klammer {
# grep -vE '\b(if|for|while|switch|catch)\b': Mit -v wirft dieser Filter alle Zeilen wieder raus, die eines der Wörter if, for, while, switch oder catch enthalten und \b sorgt dafür, dass nur ganze Wörter gemeint sind
# wc -l: Zählt, wie viele Zeilen diese drei Filter überlebt haben 
# tr -d ' ': Sorgt dafür, dass alle Leerzeichen vor der Zahl entfernt werden
METHODEN=$(echo "$CLEAN_CODE" | grep -E '^\s*(public|private|protected|static|final|abstract|synchronized|\s)*[a-zA-Z0-9_<>\[\]]+\s+[a-zA-Z0-9_]+\s*\([^;]*\)\s*\{' | grep -vE '\b(if|for|while|switch|catch)\b' | wc -l | tr -d ' ')

# (III) Vorkommen von System.out.println zählen
# echo "$CLEAN_CODE" | grep -o 'System\.out\.println' | wc -l: Durch grep -o wird jedes println im bereinigten Code gefunden und untereinander in einzelne Zeilen geschrieben, wc -l zählt sie
PRINTLN_COUNT=$(echo "$CLEAN_CODE" | grep -o 'System\.out\.println' | wc -l | tr -d ' ')

# (IV) Verstöße gegen Formatierungs-Richtlinie (2): Leerzeichen um Operatoren
# grep -oE: Es wird nach fehlenden Leerzeichen zwischen Operatoren ([-=+*/%<>], ==, !=, <=, >=, &&, || usw.) und einer Zahl/Variable gesucht. Also entweder: 
#   [Zahl/Buchstabe/Klammer][Operator] (z. B. a+)
#   [Operator][Zahl/Buchstabe/Klammer] (z. B. +b)
# grep -vE '(\+\+|--|->)': i++ und i-- (sowie ->) werden herausgefiltert, da in Java so eine Schreibweise erlaubt ist
# wc -l: Alle gefundenen Fehler zusammenzählen
VERSTOESSE=$(echo "$CLEAN_CODE" | grep -oE '([a-zA-Z0-9_)\]](\+=|-=|\*=|/=|%=|==|!=|<=|>=|&&|\|\||[-=+*/%<>]))|((\+=|-=|\*=|/=|%=|==|!=|<=|>=|&&|\|\||[-=+*/%<>])[a-zA-Z0-9_(\[])' | grep -vE '(\+\+|--|->)' | wc -l | tr -d ' ')


# Ausgabe der Ergebnisse
echo "Zeilen: $ZEILEN"
echo "Methoden: $METHODEN"
echo "System.out.println Vorkommen: $PRINTLN_COUNT"
echo "Verstöße gegen Formatierungsrichtlinie (2): $VERSTOESSE"
