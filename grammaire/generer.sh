#!/bin/sh
# Regenere le parser ANTLR (src/langage/antlr) a partir de Commandes.g4.
# A relancer apres toute modification de la grammaire.
set -e
cd "$(dirname "$0")"
java -jar ../lib/antlr4-4.13.2-complete.jar -visitor -no-listener \
     -package langage.antlr -o ../src/langage/antlr -Xexact-output-dir Commandes.g4
