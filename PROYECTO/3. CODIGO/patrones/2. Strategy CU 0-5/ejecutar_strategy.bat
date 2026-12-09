@echo off
chcp 65001 >nul
title Consola - DemoStrategy
cd /d "%~dp0"
cls
echo ^> javac -encoding UTF-8 -d out bocatto\*.java bocatto\modelo\*.java bocatto\strategy\*.java bocatto\control\*.java
javac -encoding UTF-8 -d out bocatto\*.java bocatto\modelo\*.java bocatto\strategy\*.java bocatto\control\*.java
echo.
echo ^> java -cp out bocatto.DemoStrategy
echo.
java -cp out bocatto.DemoStrategy
echo.
pause
