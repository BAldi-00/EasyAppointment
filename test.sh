#!/bin/sh
# Compila ed esegue i test della logica (senza interfaccia grafica).
cd "$(dirname "$0")" || exit 1
rm -rf out-test && mkdir -p out-test
javac -encoding UTF-8 -cp lib/gson-2.10.1.jar -d out-test $(find src -name "*.java" ! -path "src/view/*" ! -name "Main.java") test/TestRunner.java || exit 1
java -cp out-test:lib/gson-2.10.1.jar TestRunner
