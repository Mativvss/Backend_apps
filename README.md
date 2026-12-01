# Backend: Junta de Vecinos Población Zaror

Microservicios **Spring Boot 4 (Java 21)** con **MySQL 8.4** y **Docker Compose**, autenticación **JWT** y control de acceso por rol. Es el servidor de la app Android del proyecto (entregada por separado).

**Integrantes:** Matías Franke y Fernanda Viveros · **Asignatura:** DSY1105 · **Evaluación Parcial 4 (entrega 3)**

## Arquitectura

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `api-gateway` | 9090 | Punto de entrada único; enruta por ruta (Spring Cloud Gateway) |
| `ms-admin` | 9094 | Usuarios, roles, login/registro y emisión del JWT (BCrypt) |
| `ms-reservas` | 9092 | Dependencias, reservas e historial de estados; regla de no solapar horarios |
| `ms-finanzas` | 9093 | Categorías, movimientos, pagos, comprobantes e informes |
| `mysql` | 3307 (host) | Bases `bd_admin`, `bd_reservas`, `bd_finanzas` (se crean solas) |

Cada microservicio sigue capas: `controller` → `service` → `repository` (Spring Data JPA) → `model`, con `dto`, `config` y `exception`. Todos validan el JWT con la misma clave (`SECRET`).

## Requisitos
- Docker Desktop (motor en ejecución)
- JDK 21 (con `JAVA_HOME` apuntando a él)

## Cómo ejecutar
En esta carpeta:
- **Windows (PowerShell):** `.\iniciar.bat`
- **Mac/Linux:** `./iniciar.sh` (si no tiene permiso: `chmod +x *.sh`)

Compila los 4 proyectos (cada uno debe terminar en `BUILD SUCCESS`) y levanta los 5 contenedores. La primera vez demora varios minutos.

Comprobar:
```
docker ps
curl http://localhost:9090/dependencias
```
Deben verse 5 contenedores y un JSON con 3 dependencias.

Apagar: `./detener.sh` (o `.\detener.bat`). Volver a levantar sin recompilar: `docker compose up -d`.

## Cuentas de prueba (las crea el backend al iniciar; datos ficticios)

| Rol | Correo | Contraseña |
|---|---|---|
| Admin | admin@zaror.cl | Admin1234 |
| Directiva | directiva@zaror.cl | Directiva123 |
| Tesorería | tesoreria@zaror.cl | Tesoreria123 |
| Vecino | vecino@zaror.cl | Vecino1234 |

## Endpoints (todos a través del gateway, `http://localhost:9090`)

**Autenticación y usuarios (ms-admin)**
- `POST /auth/login`, `POST /auth/register`
- `GET/POST /usuarios`, `PUT/DELETE /usuarios/{id}` (solo ADMIN)

**Dependencias y reservas (ms-reservas)**
- `GET /dependencias` (público), `POST /dependencias`, `PUT/DELETE /dependencias/{id}` (ADMIN)
- `GET /reservas/calendario` (público), `GET/POST /reservas`, `GET /reservas/{id}`, `PUT /reservas/{id}`
- `PUT /reservas/{id}/estado` (DIRECTIVA/ADMIN), `PUT /reservas/{id}/cancelar`, `GET /reservas/{id}/historial`
- `DELETE /reservas/{id}` (ADMIN)

**Finanzas (ms-finanzas)**
- `GET /categorias`
- `GET/POST /movimientos`, `PUT /movimientos/{id}/anular`, `DELETE /movimientos/{id}`
- `GET/POST /movimientos/{id}/comprobantes`
- `GET/POST /pagos`
- `GET /informes/resumen`, `GET /informes/transparencia` (público)

Los códigos de error siguen HTTP: 400 datos inválidos, 401 sin sesión, 403 sin permiso, 404 no existe, 409 conflicto (por ejemplo, horario ya reservado).

## Reglas de negocio destacadas
- No se puede reservar un horario que choque con una reserva **confirmada** (409). Se vuelve a validar al confirmar.
- Rechazar o pedir ajuste exige una observación.
- Un movimiento anulado no se puede modificar; para eliminar un movimiento hay que eliminar antes su pago asociado.
- Un pago repetido (misma reserva, monto y referencia) se rechaza con 409.
- ms-finanzas consulta a ms-reservas (por el gateway, con `RestClient`) para comprobar que la reserva exista.

## Variables de entorno (`docker-compose.yml`)
`DB_HOST=mysql`, `DB_USER=root`, `DB_PASS` (vacía), `SECRET` (clave compartida del JWT).
