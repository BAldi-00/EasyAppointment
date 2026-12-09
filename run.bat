@echo off
cd /d "%~dp0"
if not exist EasyAppointment.jar call build.bat
java -jar EasyAppointment.jar %*
