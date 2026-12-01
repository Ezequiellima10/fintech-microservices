# Fintech Microservices

Migración del monolito modular [fintech-api](https://github.com/Ezequiellima10/fintech-api) a microservicios con Spring Cloud. Trabajo final de la Diplomatura FinTech (UTN BA).

Dos servicios de negocio (usuarios y cuentas) que se descubren con **Eureka**, se comunican con **OpenFeign** y toman toda su configuración de un **Config Server** que lee este mismo repositorio en GitHub.

## Arquitectura

```mermaid
flowchart LR
    GH[(GitHub<br/>config-repo/)] --> CS[config-server<br/>:8888]
    CS -. configuración .-> CU[customer-service<br/>:8081]
    CS -. configuración .-> PR[product-service<br/>:8082]
    CU -- registro --> EU[eureka-server<br/>:8761]
    PR -- registro --> EU
    CU -- Feign --> PR
    CU --- DB1[(H2 customers)]
    PR --- DB2[(H2 products)]
```

| Proyecto | Puerto | Contenido |
|---|---|---|
| config-server | 8888 | `@EnableConfigServer`. Lee `config-repo/` desde GitHub (rama `main`) |
| eureka-server | 8761 | `@EnableEurekaServer` |
| customer-service | 8081 | Dominio `user` + cliente Feign hacia product-service |
| product-service | 8082 | Dominios `account` y `transaction` (cuentas, movimientos y transferencias) |

En un banco, las cuentas son los productos del cliente: por eso `customer-service` contiene usuarios y `product-service` contiene cuentas y movimientos.

## Requisitos

- **JDK 21** (con `JAVA_HOME` apuntando a él).
- **Git** y conexión a internet (el Config Server lee la configuración desde GitHub).
- No hace falta instalar Maven (cada proyecto trae `mvnw`) ni una base de datos (se usa H2 en memoria).

Versiones: Spring Boot 4.1.3 y Spring Cloud 2025.1.5.

## Cómo levantarlo

```bash
git clone https://github.com/Ezequiellima10/fintech-microservices.git
cd fintech-microservices
```

Levantar cada servicio en **una terminal distinta y en este orden**, esperando a que cada uno termine de arrancar:

| # | Servicio | Comando | Cómo verificar |
|---|---|---|---|
| 1 | config-server | `cd config-server && ./mvnw spring-boot:run` | http://localhost:8888/customer-service/default muestra `customer-service.yml` en `propertySources` |
| 2 | eureka-server | `cd eureka-server && ./mvnw spring-boot:run` | http://localhost:8761 abre el dashboard |
| 3 | product-service | `cd product-service && ./mvnw spring-boot:run` | El log dice `Tomcat started on port 8082` |
| 4 | customer-service | `cd customer-service && ./mvnw spring-boot:run` | El log dice `Tomcat started on port 8081` |

En Windows, usar `mvnw.cmd spring-boot:run`.

## Configuración centralizada

Toda la configuración de los servicios vive en [`config-repo/`](config-repo), que el Config Server lee **desde GitHub** (rama `main`), no desde la carpeta local:

| Archivo | Contenido |
|---|---|
| `application.yaml` | URL de Eureka, común a todos |
| `customer-service.yml` | Puerto, datasource, timeouts de Feign y nombre del servicio destino |
| `product-service.yml` | Puerto y datasource |

Cada servicio solo tiene en local su `spring.application.name` y la URL del Config Server (`spring.config.import`): es lo que necesita para pedir el resto. config-server y eureka-server tienen su configuración local.

Las credenciales de base de datos se resuelven con variables de entorno (`${CUSTOMER_DB_PASSWORD:}`) y tienen valores por defecto para H2: no hace falta configurar nada.

Por simplicidad de entrega, todo está en un solo repositorio, con cuatro proyectos Maven independientes. En producción, `config-repo` iría en un repositorio propio con acceso restringido.

## URLs útiles

| | customer-service | product-service |
|---|---|---|
| Swagger | http://localhost:8081/swagger-ui.html | http://localhost:8082/swagger-ui.html |
| Consola H2 | http://localhost:8081/h2-console (`jdbc:h2:mem:customers`, usuario `sa`) | http://localhost:8082/h2-console (`jdbc:h2:mem:products`, usuario `sa`) |

## Endpoints

### customer-service (8081)

| Método | Path | Respuestas |
|---|---|---|
| POST | `/api/users` | 201, 400, 409 |
| GET | `/api/users` | 200 (paginado) |
| GET | `/api/users/{id}` | 200, 404 |
| PUT | `/api/users/{id}` | 200, 400, 404, 409 |
| GET | `/api/users/{id}/accounts` | 200, 404, 503 (llama a product-service por Feign) |

### product-service (8082)

| Método | Path | Respuestas |
|---|---|---|
| POST | `/api/accounts` | 201, 400, 409 |
| GET | `/api/accounts` | 200 (paginado) |
| GET | `/api/accounts/{id}` | 200, 404 |
| PUT | `/api/accounts/{id}` | 200, 400, 404, 409 |
| DELETE | `/api/accounts/{id}` | 204, 404, 422 (cierre lógico) |
| GET | `/api/accounts/holder/{holderId}` | 200 (lista; vacía si no tiene cuentas) |
| POST | `/api/accounts/{accountId}/deposit` | 201, 400, 404, 409 |
| POST | `/api/accounts/{accountId}/withdraw` | 201, 400, 404, 409, 422 |
| POST | `/api/transfers` | 201, 400, 404, 409, 422 |
| GET | `/api/accounts/{accountId}/transactions` | 200 (paginado), 404 |
| GET | `/api/transactions/{id}` | 200, 404 |

Códigos: **409** para duplicados u operar sobre una cuenta cerrada; **422** para reglas de negocio (fondos insuficientes, transferir a la misma cuenta, cerrar con saldo); **503** cuando product-service no está disponible.

### Flujo principal: cuentas de un usuario vía Feign

**1. Crear el usuario**

```http
POST http://localhost:8081/api/users
Content-Type: application/json

{ "username": "Messi", "email": "messi@gmail.com" }
```

```json
201 Created
{ "id": 1, "username": "Messi", "email": "messi@gmail.com", "createdAt": "2026-11-30T17:42:27" }
```

**2. Crear una cuenta para ese usuario** (`holderId` = id del usuario)

```http
POST http://localhost:8082/api/accounts
Content-Type: application/json

{ "holderId": 1, "alias": "messi.ahorro", "accountType": "SAVINGS", "overdraftLimit": 0 }
```

```json
201 Created
{ "id": 1, "balance": 0, "holderId": 1, "alias": "messi.ahorro", "accountType": "SAVINGS", "createdAt": "2026-11-30T17:43:10", "overdraftLimit": 0, "active": true }
```

**3. Consultar las cuentas del usuario desde customer-service**

```http
GET http://localhost:8081/api/users/1/accounts
```

```json
200 OK
[ { "id": 1, "balance": 0.00, "holderId": 1, "alias": "messi.ahorro", "accountType": "SAVINGS", "createdAt": "2026-11-30T17:43:10", "overdraftLimit": 0, "active": true } ]
```

customer-service primero verifica que el usuario exista (si no, **404** sin llamar a product-service) y después pide las cuentas por Feign, resolviendo `product-service` en Eureka. Si product-service no responde:

```json
503 Service Unavailable
{ "statusCode": 503, "dateTime": "2026-11-30T17:42:27", "errorMessage": "No se pudieron obtener las cuentas del usuario" }
```

## Colección de Postman

[`postman/fintech-microservices.postman_collection.json`](postman/fintech-microservices.postman_collection.json): importarla en Postman y correrla con el **Runner**, en orden, con los servicios **recién levantados** (los ids dependen de que las bases estén vacías).

- Variables: `customerUrl` (8081) y `productUrl` (8082).
- Cada request tiene en el nombre el código HTTP esperado.
- La carpeta 7 (503) es manual: hay que apagar product-service antes de ejecutarla.

## Decisiones de diseño

- **Cuentas y movimientos en el mismo servicio.** Una transferencia bloquea dos cuentas, mueve los saldos y graba dos movimientos en una sola transacción (`@Transactional`). Separados en dos servicios, haría falta una saga con compensaciones.
- **`holderId` sin clave foránea y una base por servicio.** La relación `@ManyToOne User` del monolito pasó a un `Long holderId` con índice. Una FK entre servicios obligaría a compartir la base: sería un monolito distribuido.
- **Comunicación en una sola dirección: customer → product.** product-service no valida que el titular exista, porque llamar a customer-service armaría un ciclo. Por eso crear una cuenta con un titular inexistente responde 201. La salida sin ciclo sería crear las cuentas a través de customer-service.
- **Qué configuración queda local.** Los servicios solo conocen su nombre y la URL del Config Server, sin `optional:`: si la configuración no llega, el servicio no arranca y el error lo dice, en lugar de levantar con valores por defecto.
- **Fallas entre servicios → 503.** El service captura `FeignException` (servicio fuera de Eureka, caído o con timeout) y lanza una excepción propia que el `@RestControllerAdvice` traduce a 503. Los timeouts de Feign (3 s de conexión y 5 s de lectura) están en `config-repo/`. Ninguna llamada Feign ocurre dentro de una transacción de base de datos.
- **Bloqueo pesimista ordenado.** Depósitos, extracciones y transferencias bloquean la cuenta (`PESSIMISTIC_WRITE`) para evitar el *lost update*. En las transferencias, las dos cuentas se bloquean siempre en orden por id para evitar deadlocks entre A→B y B→A.
