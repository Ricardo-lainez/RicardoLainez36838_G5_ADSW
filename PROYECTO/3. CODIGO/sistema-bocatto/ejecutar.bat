@echo off
chcp 65001 >nul
title Sistema Bocatto - Servidor
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo No se encontro Java. Instala el JDK 8 o superior y vuelve a intentar.
  pause
  exit /b 1
)
if not exist bocatto.jar call compilar.bat
java -Dfile.encoding=UTF-8 -jar bocatto.jar
pause
