# Evidencia de pruebas y ejecución

## ✅ Pruebas unitarias ejecutadas

![Resultado de mvn test](evidencia-tests.png)

```
mvn clean test
...
[INFO] Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

| Clase de test | Nº tests | Qué cubre |
|---|---|---|
| `PedidoServiceImplTest` | 8 | Reglas de negocio: happy path, stock insuficiente, cliente/producto inexistente, cantidad inválida, listar por cliente |
| `ClienteServiceImplTest` | 4 | Crear (ok / dni duplicado), buscar (ok / not found) |
| `ProductoServiceImplTest` | 2 | Crear y listar |
| `PedidoControllerTest` | 5 | Capa web: 201, 400, 404, 409, 200 |
| `ClienteControllerTest` | 3 | 201, 400, 404 |
| `ProductoControllerTest` | 3 | 201, 400, 200 |
| `MappersTest` | 3 | Cliente/Producto/Pedido mappers |
| `BaseResponseTest` | 3 | Patrón Builder (ok / error / builder) |
| `PedidosApplicationTests` | 1 | Carga de contexto Spring |
| **TOTAL** | **32** | |

Los tres tests **obligatorios** del examen (con los nombres sugeridos) están en `PedidoServiceImplTest`:
- `crearPedido_cuandoDatosSonValidos_retornaPedidoCreado()`
- `crearPedido_cuandoStockEsInsuficiente_lanzaStockInsuficienteException()`
- `buscarPedido_cuandoNoExiste_lanzaPedidoNotFoundException()`

## 📊 Cobertura (JaCoCo)
**Total: 93 % líneas · 89 % métodos.** Reporte HTML: `target/site/jacoco/index.html`.

| Paquete | Cobertura líneas |
|---|---|
| config | 100 % |
| controller | 86 % |
| entity | 100 % |
| exception | 78 % |
| service.impl | 97 % |
| mapper | 100 % |
| response | 100 % |

## 🌐 Evidencia de la API en ejecución (PostgreSQL real)

**Crear producto** — `POST /api/productos`
```json
{"codigo":201,"mensaje":"Producto creado correctamente","objeto":{"id":1,"nombre":"Teclado mecanico","descripcion":"RGB","precio":150.00,"stock":20,"estado":true}}
```

**Crear cliente** — `POST /api/clientes`
```json
{"codigo":201,"mensaje":"Cliente creado correctamente","objeto":{"id":1,"nombre":"Juan","apellido":"Perez","dni":"12345678","correo":"juan.perez@gmail.com","fechaRegistro":"2026-06-17T18:37:01"}}
```

**Crear pedido** (2 teclados + 1 mouse) — `POST /api/pedidos`
```json
{"codigo":201,"mensaje":"Pedido creado correctamente","objeto":{"id":1,"cliente":"Juan Perez","estado":"CREADO","total":380.00,"detalles":[{"productoId":1,"nombreProducto":"Teclado mecanico","cantidad":2,"precioUnitario":150.00,"subtotal":300.00},{"productoId":2,"nombreProducto":"Mouse gamer","cantidad":1,"precioUnitario":80.00,"subtotal":80.00}]}}
```
> El total **380.00** se calcula correctamente y el **stock se descuenta** (20→18, 5→4).

**Error stock insuficiente** — `POST /api/pedidos` (pide 99, stock 4)
```json
{"codigo":409,"mensaje":"Stock insuficiente para el producto 'Mouse gamer'. Disponible: 4, solicitado: 99","objeto":null}
```

**Error pedido inexistente** — `GET /api/pedidos/999`
```json
{"codigo":404,"mensaje":"No se encontro el pedido con id 999","objeto":null}
```

**Error de validación** — `POST /api/clientes` (sin dni, correo inválido)
```json
{"codigo":400,"mensaje":"dni: El dni es obligatorio, correo: El correo no tiene un formato valido","objeto":null}
```

## ▶️ Cómo reproducir
```bash
# 1. Crear la BD
psql -U postgres -c "CREATE DATABASE db_pedidos;"
# 2. Tests + cobertura
mvn clean test
# 3. Levantar la API
mvn spring-boot:run
# 4. Probar con la coleccion de Postman: postman/API-Gestion-Pedidos.postman_collection.json
#    o con Swagger UI: http://localhost:8080/swagger-ui.html
```
