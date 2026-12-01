#!/usr/bin/env bash
# Igual que build-all.bat pero para Mac/Linux.
set -e
for d in api-gateway ms-admin ms-reservas ms-finanzas; do
  (cd "$d" && ./mvnw clean package -DskipTests -s ../configuracion-maven/settings.xml)
done
