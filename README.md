# Pixel & Play — Backend (Spring Boot + SQLite + JWT)

API REST de la tienda Pixel & Play: catálogo, cuentas con roles y compras.
Proyecto de DSY1104 Desarrollo Fullstack II (Duoc UC) — Examen Final Transversal.

**Grupo 1:** Francisco Figueroa, Jose Salas, Santiago Vega y Benjamin Jorquera.
**Frontend:** repositorio `pixelplay-frontend` (React + Vite, puerto 5173).

## Tecnologías

| Uso | Herramienta |
|---|---|
| Framework | Spring Boot 4.1.3 (Maven) |
| Persistencia | Spring Data JPA (Hibernate 7) + SQLite (`sqlite-jdbc`, `hibernate-community-dialects`) |
| Seguridad | Spring Security 7.1 + JWT del *resource server* de Spring (Nimbus JOSE, HS256) + BCrypt |
| Validación | Bean Validation (`@Valid`, `@NotBlank`, `@Min`, `@Pattern`) |
| Código repetitivo | Lombok (`@Data`, `@Builder`, `@RequiredArgsConstructor`, `@Slf4j`) |
| Documentación | springdoc-openapi 3.2 (Swagger UI) |

## Requisitos

- JDK 17 o superior (probado con JDK 25).
- No es necesario instalar Maven: se incluye el *wrapper* (`mvnw` / `mvnw.cmd`).

## Ejecución

```bash
./mvnw spring-boot:run
```

```powershell
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8081/api/v1` y Swagger en `http://localhost:8081/swagger-ui/index.html`.
La primera vez crea `pixelplay.db` con 2 categorías, 3 productos y un administrador.

### Variables de entorno (opcionales)

| Variable | Uso | Si no se define |
|---|---|---|
| `PIXELPLAY_JWT_SECRETO` | Clave para firmar los JWT (mínimo 32 caracteres) | Se genera una clave aleatoria; los tokens dejan de valer al reiniciar |
| `PIXELPLAY_ADMIN_EMAIL` | Correo del administrador inicial | `admin@duoc.cl` |
| `PIXELPLAY_ADMIN_PASSWORD` | Contraseña del administrador inicial | Se genera una y se muestra **una sola vez** en la consola |

Las claves no se escriben en el código ni en el repositorio. El administrador solo se crea si la base no tiene ninguno; para crearlo de nuevo, borrar `pixelplay.db` y reiniciar.

```powershell
$env:PIXELPLAY_ADMIN_PASSWORD = "<contraseña de prueba>"; .\mvnw.cmd spring-boot:run
```

## Arquitectura

```
src/main/java/cl/pixelplay/
├── PixelPlayApiApplication.java
├── model/        Entidades JPA: Categoria, Producto (@ManyToOne Categoria), Usuario (Rol), Compra, CompraItem
├── repository/   Interfaces JpaRepository con consultas derivadas (findByCategoriaId, findByEmailIgnoreCase…)
├── service/      Reglas de negocio; CompraService.comprar es @Transactional
├── controller/   @RestController bajo /api/v1
├── dto/          Objetos de entrada y salida (login, registro, usuario sin contraseña, compra)
├── security/     SecurityConfig (reglas por rol), JwtConfig (encoder/decoder), TokenService (emisión)
├── exception/    GlobalExceptionHandler (respuestas JSON con "mensaje" o "detalles")
└── config/       CorsConfig, OpenApiConfig, DataLoader (datos iniciales)
```

Flujo de una petición: **Controller** (recibe y valida con `@Valid`) → **Service** (regla de negocio) → **Repository** (JPA) → **SQLite**.

## Seguridad

1. `POST /api/v1/auth/login` compara la contraseña con el hash BCrypt y devuelve un JWT firmado con HS256.
2. El token lleva `sub` (correo), `uid`, `nombre`, `rol` y vence a las 8 horas (`pixelplay.jwt.minutos-vigencia`).
3. El frontend lo envía en `Authorization: Bearer <token>`. Spring valida firma y vencimiento y convierte el claim `rol` en `ROLE_ADMIN` o `ROLE_CLIENTE`.
4. Sin token válido la respuesta es **401**; con token sin el rol necesario, **403**.
5. La API no guarda sesiones (`STATELESS`): cerrar sesión es borrar el token en el cliente.
6. CORS solo acepta los orígenes de `pixelplay.cors.origenes` (por defecto, Vite en el puerto 5173).

## Endpoints

| Método y ruta | Uso | Acceso |
|---|---|---|
| `POST /auth/login` | `{ email, password }` → `{ token, expiraEnSegundos, usuario }` | Público |
| `POST /auth/registro` | `{ nombre, email, password }` → usuario con rol CLIENTE | Público |
| `GET /auth/yo` | Usuario del token | Con sesión |
| `GET /categorias`, `GET /categorias/{id}` | Listar y obtener | Público |
| `POST`, `PUT /{id}`, `DELETE /{id}` en `/categorias` | CRUD (no elimina si tiene productos) | ADMIN |
| `GET /productos` | Listar (`?categoriaId=1` o `?destacados=true`) | Público |
| `GET /productos/{id}` | Detalle | Público |
| `POST`, `PUT /{id}`, `DELETE /{id}` en `/productos` | CRUD; la categoría va anidada: `{ "categoria": { "id": 1 } }` | ADMIN |
| `GET /usuarios`, `GET/PUT/DELETE /usuarios/{id}` | Administrar cuentas (`PUT`: `{ nombre, rol }`) | ADMIN |
| `POST /compras` | `{ items: [{ productoId, cantidad }] }` → boleta | Con sesión |
| `GET /compras/mias` | Boletas del usuario del token | Con sesión |
| `GET /compras` | Todas las boletas | ADMIN |

Todas las rutas empiezan con `/api/v1`.

### Reglas de negocio

- **Compra transaccional:** valida el stock de cada producto, lo descuenta y calcula el total con los precios de la base. Si un producto no alcanza, responde 400 y no guarda nada.
- La compra queda siempre a nombre del usuario del token; el navegador no puede enviar precios ni el id del comprador.
- Nombre y precio se copian en la boleta, así que no cambia si después se edita el producto.
- El registro solo acepta correos `@duoc.cl`, `@profesor.duoc.cl` o `@gmail.com`, y contraseñas de 8 o más caracteres con una mayúscula y un número (mismas reglas que la página).
- No se puede eliminar ni quitar el rol al último ADMIN, eliminar la propia cuenta, ni eliminar un usuario con compras.
- `PUT /productos/{id}` reemplaza el producto completo (incluida la lista `imagenes`).

### Formato de errores

```json
{ "status": 400, "error": "Regla de negocio", "mensaje": "Stock insuficiente para Porta Lápices (disponible: 2, solicitado: 5)" }
{ "status": 400, "error": "Error de validación en los datos enviados", "detalles": { "precio": "El precio debe ser mayor a 0" } }
```

| Código | Cuándo |
|---|---|
| 400 | Validación (`detalles`) o regla de negocio (`mensaje`) |
| 401 | Sin token, token vencido o alterado, o credenciales incorrectas |
| 403 | Token válido sin el rol necesario |
| 404 | Recurso inexistente |

## Base de datos

`pixelplay.db` (SQLite) se crea en la carpeta desde donde se inicia la API. Hibernate crea y actualiza las tablas (`ddl-auto=update`): `categorias`, `productos`, `producto_imagenes`, `usuarios`, `compras` y `compra_items`. Se puede revisar con DB Browser for SQLite o la extensión SQLite de VS Code.

## Entrega

Comprimir el proyecto **sin** `target/` ni `pixelplay.db`.
