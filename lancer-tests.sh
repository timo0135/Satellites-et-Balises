#!/bin/sh
# Compile l'application et les tests, puis lance les tests.
cd "$(dirname "$0")" || exit 1
rm -rf out/tests
javac -d out/tests $(find src test -name '*.java') || exit 1
java -Djava.awt.headless=true -cp out/tests tests.LancerTests
