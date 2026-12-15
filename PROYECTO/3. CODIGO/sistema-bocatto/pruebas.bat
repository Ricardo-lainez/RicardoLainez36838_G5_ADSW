@echo off
chcp 65001 >nul
title Pruebas del Sistema Bocatto
cd /d "%~dp0"
if not exist bocatto.jar call compilar.bat
if exist build\pruebas rmdir /s /q build\pruebas
mkdir build\pruebas\clases
javac -encoding UTF-8 -cp bocatto.jar -d build\pruebas\clases pruebas\bocatto\PruebasBocatto.java
pushd build\pruebas
java -cp "..\..\bocatto.jar;clases" bocatto.PruebasBocatto
popd
pause
