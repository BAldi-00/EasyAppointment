#!/bin/sh
# Compila il progetto e crea EasyAppointment.jar (richiede un JDK 17 o superiore).
cd "$(dirname "$0")" || exit 1
rm -rf out && mkdir out
javac -encoding UTF-8 -cp lib/gson-2.10.1.jar -d out $(find src -name "*.java") || exit 1
jar cfm EasyAppointment.jar manifest.mf -C out . || exit 1
echo "Creato EasyAppointment.jar"
