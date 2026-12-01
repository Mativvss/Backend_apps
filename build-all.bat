@echo off
rem Compila los 4 proyectos (jar) para que docker compose pueda construir las imagenes.
cd api-gateway
call .\mvnw clean package -DskipTests -s ..\configuracion-maven\settings.xml

cd ../ms-admin
call .\mvnw clean package -DskipTests -s ..\configuracion-maven\settings.xml

cd ../ms-reservas
call .\mvnw clean package -DskipTests -s ..\configuracion-maven\settings.xml

cd ../ms-finanzas
call .\mvnw clean package -DskipTests -s ..\configuracion-maven\settings.xml
cd ..
