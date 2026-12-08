#!/bin/sh
# Compile l'application et les tests, puis lance les tests.
cd "$(dirname "$0")" || exit 1
CP=lib/antlr4-4.13.2-complete.jar
rm -rf out/tests
javac -cp "$CP" -d out/tests $(find src test -name '*.java') || exit 1
java -Djava.awt.headless=true -cp "out/tests:$CP" tests.LancerTests
