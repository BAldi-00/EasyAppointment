@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp lib\gson-2.10.1.jar -d out @sources.txt
if errorlevel 1 exit /b 1
del sources.txt
jar cfm EasyAppointment.jar manifest.mf -C out .
echo Creato EasyAppointment.jar
