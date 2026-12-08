@echo off
chcp 65001 >nul
title Consola - DemoPatronesBocatto
mode con: cols=110 lines=46
cd /d "%~dp0"
cls
echo ^> javac -encoding UTF-8 -d out bocatto\*.java bocatto\modelo\*.java bocatto\observer\*.java bocatto\strategy\*.java bocatto\control\*.java
javac -encoding UTF-8 -d out bocatto\*.java bocatto\modelo\*.java bocatto\observer\*.java bocatto\strategy\*.java bocatto\control\*.java
echo.
echo ^> java -cp out bocatto.DemoPatronesBocatto
echo.
java -cp out bocatto.DemoPatronesBocatto
echo.
pause
