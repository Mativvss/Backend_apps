@echo off
rem Compila los 4 proyectos y levanta todo (MySQL + gateway + microservicios). Requiere Java 21 (JDK) y Docker Desktop abierto.
cd /d "%~dp0"
call build-all.bat
cd /d "%~dp0"
docker compose up -d --build
echo.
echo Espera ~30 segundos y prueba: curl.exe http://localhost:9090/dependencias
