#!/usr/bin/env bash
# Compila los 4 proyectos y levanta todo (MySQL + gateway + microservicios). Requiere Java 21 (JDK) y Docker Desktop abierto.
set -e
cd "$(dirname "$0")"
chmod +x ms-*/mvnw api-gateway/mvnw build-all.sh
./build-all.sh
docker compose up -d --build
echo
echo "Esperando que el gateway responda..."
for i in $(seq 1 40); do
  if curl -fs http://localhost:9090/dependencias >/dev/null 2>&1; then echo "LISTO: http://localhost:9090"; exit 0; fi
  sleep 3
done
echo "El gateway no respondió. Revisa: docker compose logs"
exit 1
