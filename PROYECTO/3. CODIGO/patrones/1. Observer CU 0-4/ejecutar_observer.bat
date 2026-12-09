@echo off
chcp 65001 >nul
title Consola - DemoObserver
cd /d "%~dp0"
cls
echo ^> javac -encoding UTF-8 -d out bocatto\*.java bocatto\modelo\*.java bocatto\observer\*.java bocatto\control\*.java
javac -encoding UTF-8 -d out bocatto\*.java bocatto\modelo\*.java bocatto\observer\*.java bocatto\control\*.java
echo.
echo ^> java -cp out bocatto.DemoObserver
echo.
java -cp out bocatto.DemoObserver
echo.
pause
