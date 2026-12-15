@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo Compilando el Sistema Bocatto...
if exist build rmdir /s /q build
mkdir build\classes
dir /s /b src\*.java > build\fuentes.txt
javac -encoding UTF-8 -d build\classes @build\fuentes.txt
if errorlevel 1 (
  echo Hubo errores al compilar.
  pause
  exit /b 1
)
xcopy web build\classes\web /E /I /Y /Q >nul
echo Main-Class: bocatto.BocattoApp> build\manifest.txt
jar cfm bocatto.jar build\manifest.txt -C build\classes .
echo Listo: bocatto.jar
