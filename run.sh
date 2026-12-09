#!/bin/sh
# Avvia EasyAppointment. Aggiungi --demo per caricare dati di esempio.
cd "$(dirname "$0")" || exit 1
[ -f EasyAppointment.jar ] || ./build.sh || exit 1
java -jar EasyAppointment.jar "$@"
