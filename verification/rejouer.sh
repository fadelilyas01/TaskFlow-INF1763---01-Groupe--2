#!/usr/bin/env bash
# Rejoue tous les scénarios et compare les sorties aux références (macOS / Linux).
set -u
racine="$(cd "$(dirname "$0")/.." && pwd)"
temp="$(mktemp -d)"
trap 'rm -rf "$temp"' EXIT

find "$racine/src" -name '*.java' -print0 \
    | xargs -0 javac -encoding UTF-8 -d "$temp/classes" || { echo "Échec de la compilation."; exit 1; }

reussis=0
echecs=0
for scenario in "$racine"/verification/scenarios/*.in; do
    nom="$(basename "$scenario" .in)"
    # Dossier vide : chaque scénario part sans fichier de données.
    mkdir -p "$temp/$nom"
    (cd "$temp/$nom" && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
        -cp "$temp/classes" ca.inf1763.taskflow.Main < "$scenario" > sortie.txt 2> erreur.txt)
    code=$?
    if [ "$code" -eq 0 ] && [ ! -s "$temp/$nom/erreur.txt" ] \
        && diff --strip-trailing-cr "$racine/verification/references/$nom.out" "$temp/$nom/sortie.txt"; then
        echo "REUSSI : $nom"
        reussis=$((reussis + 1))
    else
        echo "ECHEC : $nom"
        cat "$temp/$nom/erreur.txt"
        echecs=$((echecs + 1))
    fi
done

echo "=== BILAN : $reussis réussi(s), $echecs échec(s) ==="
[ "$echecs" -eq 0 ] && [ "$reussis" -gt 0 ]
