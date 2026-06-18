# API REST de Gestión de Pedidos

API REST para una tienda que permite registrar **clientes**, **productos** y **pedidos**.
Cada pedido puede contener varios productos (relación uno a muchos). Desarrollada como
examen del Módulo 4 aplicando buenas prácticas de arquitectura, principios SOLID,
patrón Builder, validaciones y manejo de excepciones personalizadas.

## 🛠️ Tecnologías usadas
- Java 21
- Spring Boot 3.5
- Maven
- PostgreSQL
- Spring Data JPA / Hibernate
- Bean Validation (Jakarta)
- Lombok (patrón Builder)
- JUnit 5 + Mockito (pruebas unitarias)
- JaCoCo (cobertura)
- springdoc-openapi (Swagger)

## 🏛️ Arquitectura (capas + SOLID)
```
controller  → recibe peticiones HTTP (SRP)
service     → interfaces (OCP)  ─┐
service.impl→ lógica de negocio  ┘ inyección por constructor (DIP)
repository  → acceso a datos (Spring Data JPA)
mapper      → transforma entidad ↔ DTO (SRP)
entity      → entidades JPA
dto         → request / response
exception   → excepciones personalizadas + GlobalExceptionHandler
response    → BaseResponse<T> (envoltura estándar, patrón Builder)
```

## 🗄️ Configuración de base de datos
```sql
CREATE DATABASE db_pedidos;
```
`src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/db_pedidos
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```
> El PDF sugiere la contraseña `admin`; ajústala a la de tu PostgreSQL local
> (en este equipo es `postgres`). Las tablas se crean solas con `ddl-auto=update`.

## ▶️ Instrucciones para ejecutar
```bash
mvn clean install
mvn spring-boot:run
```
La API queda en `http://localhost:8080`.
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## 🔌 Endpoints disponibles
| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/productos` | Crear producto |
| GET  | `/api/productos` | Listar productos |
| POST | `/api/clientes` | Crear cliente |
| GET  | `/api/clientes/{id}` | Buscar cliente por ID |
| POST | `/api/pedidos` | Crear pedido |
| GET  | `/api/pedidos/{id}` | Buscar pedido por ID |
| GET  | `/api/pedidos/cliente/{clienteId}` | Listar pedidos de un cliente |

## 📦 Ejemplos de request JSON

**Crear producto** — `POST /api/productos`
```json
{
  "nombre": "Teclado mecánico",
  "descripcion": "Teclado RGB",
  "precio": 150.00,
  "stock": 20
}
```

**Crear cliente** — `POST /api/clientes`
```json
{
  "nombre": "Juan",
  "apellido": "Pérez",
  "dni": "12345678",
  "correo": "juan.perez@gmail.com"
}
```

**Crear pedido** — `POST /api/pedidos`
```json
{
  "clienteId": 1,
  "items": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 2, "cantidad": 1 }
  ]
}
```

**Respuesta estándar (`BaseResponse`)**
```json
{
  "codigo": 201,
  "mensaje": "Pedido creado correctamente",
  "objeto": {
    "id": 1,
    "cliente": "Juan Pérez",
    "total": 350.00,
    "estado": "CREADO",
    "detalles": [ ... ]
  }
}
```

## 📐 Reglas de negocio (crear pedido)
1. El cliente debe existir.
2. Cada producto debe existir.
3. La cantidad debe ser mayor a cero.
4. El producto debe tener stock suficiente (si no → `StockInsuficienteException`).
5. Se calcula el subtotal de cada detalle (`precio × cantidad`).
6. Se calcula el total del pedido.
7. Se descuenta el stock de cada producto.
8. El pedido queda con estado `CREADO`.

Todo dentro de una transacción (`@Transactional`): si algo falla, no se guarda
el pedido ni se descuenta el stock.

## ⚠️ Excepciones personalizadas
- `PedidoNotFoundException` → pedido inexistente (HTTP 404).
- `StockInsuficienteException` → stock insuficiente (HTTP 409).
- `ClienteNotFoundException` / `ProductoNotFoundException` → recurso inexistente (HTTP 404).
- Gestionadas globalmente en `GlobalExceptionHandler` con `@RestControllerAdvice`,
  devolviendo siempre un `BaseResponse`.

## 🧪 Pruebas unitarias
```bash
mvn test
```
**32 tests** (JUnit 5 + Mockito, patrón AAA) · Cobertura **93 % líneas** → `target/site/jacoco/index.html`.
Detalle y evidencias en [`docs/EVIDENCIA.md`](docs/EVIDENCIA.md).

Los 3 tests obligatorios (en `PedidoServiceImplTest`):
- `crearPedido_cuandoDatosSonValidos_retornaPedidoCreado()` — happy path.
- `crearPedido_cuandoStockEsInsuficiente_lanzaStockInsuficienteException()` — error path.
- `buscarPedido_cuandoNoExiste_lanzaPedidoNotFoundException()` — error path.

## 📮 Postman
Colección lista para importar: [`postman/API-Gestion-Pedidos.postman_collection.json`](postman/API-Gestion-Pedidos.postman_collection.json)
(11 requests: crear/listar productos, clientes, pedidos y los casos de error 409/404/400).

## 🧩 Patrón Builder
Aplicado con Lombok `@Builder` en `BaseResponse`, entidades y DTOs. Ejemplo:
```java
return BaseResponse.<PedidoResponse>builder()
        .codigo(201)
        .mensaje("Pedido creado correctamente")
        .objeto(response)
        .build();
```
