# e-commerce-api

API REST de un e-commerce personal. Cubre autenticación de cuentas, catálogo (categorías y productos), usuarios, perfiles y direcciones. No incluye carrito, pedidos ni pagos.

La documentación interactiva se genera con springdoc OpenAPI: con la aplicación en marcha, Swagger UI está en [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) y la especificación en [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

## Stack

- Java 17
- Spring Boot 4.1.0: Web, Data JPA, Security, Validation, Mail, Data Redis
- JWT con jjwt 0.12.5
- springdoc OpenAPI
- PostgreSQL 16 y Redis 7.2, definidos en [docker-compose.yml](docker-compose.yml)
- Lombok

## Arquitectura

El código sigue una arquitectura **Package-by-Feature** con capas internas por módulo (`controller`, `service`, `repository`, `model`, `dto`, `mapper`):

| Paquete | Responsabilidad |
|---|---|
| `auth` | Registro, activación, login y envío de correo |
| `categoria` | Gestión de categorías del catálogo |
| `direccion` | Direcciones postales asociadas a usuarios |
| `perfil` | Perfiles de usuario |
| `producto` | Gestión de productos y caché del catálogo |
| `usuario` | Gestión de usuarios y el enum `Rol` |
| `security` | Filtro JWT, `UserDetailsService`, `AuthorizationService` y cadena de seguridad |
| `exceptions` | Errores de dominio y el manejador global (`GlobalExceptionHandler`) |
| `config` | Configuración de OpenAPI y Redis |

```mermaid
flowchart LR
  Cliente --> SecurityFilter["Security & JWT Filter"]
  SecurityFilter --> Controllers
  Controllers --> Services
  Services --> AuthorizationService["AuthorizationService (Anti-IDOR)"]
  Services --> Repositories
  Repositories --> Postgres
  Services --> Redis
  AuthController --> JwtService
  AuthService --> EmailService
```

## Modelo de dominio

- `Usuario`: email único, contraseña, rol (`CLIENTE` o `ADMIN`) y `isEnable` (cuenta activada). Por defecto la cuenta nace desactivada.
- `Perfil`: nombre, apellido y teléfono. Relación 1:1 con `Usuario`. `Perfil` es el dueño de la clave foránea.
- `Direccion`: título, calle, ciudad, provincia, código postal y país. Varias direcciones por usuario.
- `Categoria`: nombre único y descripción. Una categoría tiene muchos `Producto`.
- `Producto`: nombre, descripción, precio, stock, URL de imagen y categoría obligatoria.

El registro público crea el usuario y el perfil en la misma transacción (`CascadeType.ALL`).

## Requisitos y arranque

Hace falta JDK 17, Docker y el wrapper de Maven del repositorio.

1. Levantar PostgreSQL y Redis:

```bash
docker compose up -d
```

Postgres escucha en `localhost:5432` (base `ecommerce_db`, usuario `ecommerce_user`). Redis escucha en `localhost:6379`.

2. Arrancar la API:

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux o macOS
./mvnw spring-boot:run
```

El servidor usa el puerto **8080**.

### Configuración

Los valores viven en [src/main/resources/application.properties](src/main/resources/application.properties). Las claves relevantes son:

| Clave | Uso |
|---|---|
| `spring.datasource.*` | Conexión a PostgreSQL y pool HikariCP |
| `spring.jpa.hibernate.ddl-auto` | Hoy vale `create-drop`: Hibernate recrea el esquema al arrancar y lo borra al parar |
| `spring.sql.init.mode` | Hoy vale `always`: [data.sql](src/main/resources/data.sql) se ejecuta en cada arranque, después de crear las tablas |
| `application.security.jwt.secret-key` | Clave HMAC del JWT |
| `application.security.jwt.expiration` | Vida del access token, en milisegundos (24 h en la configuración actual) |
| `application.security.verification-url` | Base del enlace que se pone en el correo de activación (`/api/v1/auth/activateAccount`) |
| `spring.mail.*` | SMTP. La configuración actual apunta a Mailtrap |
| `spring.data.redis.host` / `port` | Redis para la caché de catálogo |

El archivo de properties contiene secretos locales (clave JWT, SMTP y contraseña de base de datos). Este README no los reproduce. Conviene sustituirlos por variables de entorno antes de publicar el repositorio.

Hay un bloque comentado para H2 en memoria y la consola en `/h2-console`. El perfil activo es PostgreSQL.

## Seguridad

La sesión es stateless y CSRF está desactivado. [SecurityConfig](src/main/java/com/api/security/config/SecurityConfig.java) implementa control de acceso basado en roles (RBAC) y deja públicos estos caminos:

- `/api/v1/auth/**`
- `GET /api/productos/**` (catálogo público de productos)
- `GET /api/categorias/**` (catálogo público de categorías)
- `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`
- `/error`

### Control de Acceso por Roles (RBAC) y Protección Anti-IDOR:

- **Rol `ADMIN`:** Acceso total para crear, editar o eliminar productos y categorías (`POST`, `PUT`, `DELETE`), gestionar usuarios (`/api/usuarios/**`) y consultar el listado global de perfiles (`GET /api/perfiles`).
- **Rol `CLIENTE`:** Puede consultar libremente el catálogo público, y gestionar únicamente su propio perfil y sus propias direcciones.
- **Protección Anti-IDOR:** A través de [AuthorizationService](src/main/java/com/api/security/service/AuthorizationService.java), las operaciones sobre perfiles y direcciones validan en tiempo real que el usuario autenticado sea el dueño legítimo de los datos o un administrador. Si un cliente intenta ver o manipular datos de otro usuario, el sistema responde **403 Forbidden**.
- **Respuestas 401 y 403 estandarizadas:** Mediante `AuthenticationEntryPoint` y `AccessDeniedHandler`, los accesos sin autenticar o sin permisos suficientes devuelven un JSON estructurado con `ErrorResponse`.

El filtro JWT lee la cabecera `Authorization: Bearer <token>`, valida la firma y carga el usuario. La cuenta debe estar activada (`isEnable = true`). Las contraseñas del registro público se guardan con BCrypt.

## Autenticación

### 1. Registro

`POST /api/v1/auth/register`

Crea un usuario con rol `CLIENTE`, `isEnable = false` y su perfil. Si el email ya existe, el servicio lanza `IllegalArgumentException`, que está mapeada a **400 Bad Request** en `GlobalExceptionHandler`.

Cuerpo:

```json
{
  "email": "ana@example.com",
  "password": "secreto12",
  "nombre": "Ana",
  "apellido": "Gómez",
  "telefono": "600111222"
}
```

Respuesta `200`:

```json
{
  "mensaje": "Registro exitoso. ...",
  "activationToken": "<jwt de verificación>"
}
```

El token de activación caduca a las 24 horas (`application.security.jwt.verification-expiration`, valor por defecto del servicio). El correo se envía por el SMTP configurado. El enlace del mensaje se construye con `application.security.verification-url`, apuntando directamente a `/api/v1/auth/activateAccount?token=<activationToken>`.

### 2. Activación

`GET /api/v1/auth/activateAccount?token=<activationToken>`

Respuesta `200` en texto plano: cuenta activada, o aviso de que ya lo estaba. Un token inválido o caducado produce `IllegalArgumentException` (**400 Bad Request** con `ErrorResponse`).

### 3. Login

`POST /api/v1/auth/login`

```json
{
  "email": "ana@example.com",
  "password": "secreto12"
}
```

Respuesta `200`:

```json
{
  "authorizationToken": "<jwt>",
  "type": "Bearer",
  "email": "ana@example.com",
  "rol": "CLIENTE"
}
```

Credenciales incorrectas o cuenta sin activar responden **401** con un texto plano (`BadCredentialsException` o `DisabledException`), generado en el propio controlador.

### Ejemplo encadenado

```bash
# Catálogo público (no requiere token)
curl -s http://localhost:8080/api/productos

# Registro
curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"ana@example.com\",\"password\":\"secreto12\",\"nombre\":\"Ana\",\"apellido\":\"Gomez\",\"telefono\":\"600111222\"}"

# Activación: sustituir TOKEN por activationToken
curl -s "http://localhost:8080/api/v1/auth/activateAccount?token=TOKEN"

# Login
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"ana@example.com\",\"password\":\"secreto12\"}"

# Ruta protegida con validación Anti-IDOR (sustituir ID_USUARIO y ACCESS_TOKEN)
curl -s http://localhost:8080/api/direcciones/usuario/ID_USUARIO \
  -H "Authorization: Bearer ACCESS_TOKEN"
```

En Swagger UI, el esquema `bearerAuth` pide el access token para probar las rutas protegidas.

## Endpoints

El acceso se divide en tres niveles: **Público**, **Autenticado (Dueño / ADMIN)** y **Solo `ADMIN`**.

### Auth — `/api/v1/auth`

| Método | Ruta | Acceso | Éxito | Cuerpo |
|---|---|---|---|---|
| `POST` | `/register` | Público | 200 `RegisterResponseDTO` | `email`, `password`, `nombre`, `apellido`, `telefono` |
| `GET` | `/activateAccount?token=` | Público | 200 texto | — |
| `POST` | `/login` | Público | 200 `AuthResponseDTO` | `email`, `password` |

### Productos — `/api/productos`

| Método | Ruta | Acceso | Éxito | Notas |
|---|---|---|---|---|
| `POST` | `/` | `ADMIN` | 201 `ProductoResponseDTO` | Crea el producto en la categoría indicada |
| `GET` | `/` | Público | 200 lista | |
| `GET` | `/{id}` | Público | 200 `ProductoResponseDTO` | |
| `PUT` | `/{id}` | `ADMIN` | 200 `ProductoResponseDTO` | Actualiza un producto existente |
| `DELETE` | `/{id}` | `ADMIN` | 200 texto | |

Cuerpo de alta y modificación:

```json
{
  "nombre": "Auriculares",
  "descripcion": "Inalámbricos",
  "precio": 59.90,
  "stock": 20,
  "imagenUrl": "https://example.com/auriculares.jpg",
  "categoriaId": 1
}
```

La respuesta incluye `id`, `nombre`, `descripcion`, `precio`, `stock`, `imagenUrl` y `nombreCategoria`.

### Categorías — `/api/categorias`

| Método | Ruta | Acceso | Éxito | Notas |
|---|---|---|---|---|
| `POST` | `/` | `ADMIN` | 201 `CategoriaResponseDTO` | Crea una nueva categoría |
| `GET` | `/` | Público | 200 lista | Lista de `CategoriaResponseDTO` (`id`, `nombre`, `descripcion`) |
| `GET` | `/{id}` | Público | 200 `CategoriaResponseDTO` | |
| `PUT` | `/{id}` | `ADMIN` | 200 `CategoriaResponseDTO` | Actualiza nombre y/o descripción |
| `DELETE` | `/{id}` | `ADMIN` | 200 texto | Borra si no tiene productos asociados |

Cuerpo de alta y modificación:

```json
{
  "nombre": "Periféricos",
  "descripcion": "Dispositivos de entrada y salida"
}
```

### Usuarios — `/api/usuarios`

| Método | Ruta | Acceso | Éxito | Notas |
|---|---|---|---|---|
| `POST` | `/` | `ADMIN` | 201 `UsuarioResponseDTO` | Crea un `CLIENTE` |
| `GET` | `/` | `ADMIN` | 200 lista | |
| `GET` | `/{id}` | `ADMIN` | 200 `UsuarioResponseDTO` | |
| `DELETE` | `/{id}` | `ADMIN` | 200 texto | |

Cuerpo: `email` y `password`. La respuesta devuelve `id`, `email` y `rol` (nunca la contraseña).

Este alta es distinta del registro público: el mapper guarda la contraseña tal como llega, sin BCrypt, y la cuenta queda con `isEnable` en falso. Para obtener un usuario que pueda iniciar sesión, usa `/api/v1/auth/register` y la activación.

### Perfiles — `/api/perfiles`

| Método | Ruta | Acceso | Éxito | Notas |
|---|---|---|---|---|
| `POST` | `/` | Dueño / `ADMIN` | 201 `PerfilResponseDTO` | Un perfil por usuario |
| `GET` | `/` | `ADMIN` | 200 lista | Listado global de perfiles |
| `GET` | `/{idUsuario}` | Dueño / `ADMIN` | 200 `PerfilResponseDTO` | Busca por id de usuario, no por id de perfil |
| `PUT` | `/{idUsuario}` | Dueño / `ADMIN` | 200 `PerfilResponseDTO` | Actualiza nombre, apellido o teléfono |

Cuerpo de alta y actualización:

```json
{
  "nombre": "Ana",
  "apellido": "Gómez",
  "telefono": "600111222",
  "idUsuario": 2
}
```

La respuesta incluye `id`, `nombre`, `apellido`, `telefono` e `idUsuario`.

### Direcciones — `/api/direcciones`

| Método | Ruta | Acceso | Éxito | Notas |
|---|---|---|---|---|
| `POST` | `/{idUsuario}` | Dueño / `ADMIN` | 201 `DireccionResponseDTO` | Crea dirección para el usuario indicado |
| `GET` | `/usuario/{idUsuario}` | Dueño / `ADMIN` | 200 lista | Lista todas las direcciones del usuario |
| `GET` | `/{id}` | Dueño / `ADMIN` | 200 `DireccionResponseDTO` | Obtiene una dirección por su id |
| `PUT` | `/{id}` | Dueño / `ADMIN` | 200 `DireccionResponseDTO` | Actualiza los datos de una dirección |
| `DELETE` | `/{id}` | Dueño / `ADMIN` | 200 texto | Elimina una dirección por su id |

Cuerpo de alta y actualización:

```json
{
  "titulo": "Casa",
  "calle": "Calle Mayor 12",
  "ciudad": "Madrid",
  "provincia": "Madrid",
  "codigoPostal": "28001",
  "pais": "España"
}
```

La respuesta incluye `id`, `titulo`, `calle`, `ciudad`, `provincia`, `codigoPostal`, `pais` e `idUsuario`.

## Validaciones

Bean Validation (`@Valid`) se aplica en los cuerpos de todas las operaciones de escritura: autenticación (registro y login), productos (`POST` y `PUT`), categorías (`POST` y `PUT`), usuarios (`POST`), perfiles (`POST` y `PUT`) y direcciones (`POST` y `PUT`).

| Campo | Regla |
|---|---|
| Email | Obligatorio y con formato de email |
| Contraseña (registro y alta de usuario) | Obligatoria, mínimo 8 caracteres |
| Nombre, apellido, teléfono (registro) | Obligatorios. Teléfono de registro: máximo 20 caracteres |
| Teléfono de perfil | Obligatorio, máximo 9 caracteres |
| Nombre de categoría | Obligatorio, máximo 50 caracteres |
| Descripción de categoría | Máximo 255 caracteres |
| Precio | Obligatorio, mínimo `0.01` |
| Stock | Obligatorio, mínimo 0 |
| Descripción de producto | Máximo 500 caracteres |
| `categoriaId` | Obligatorio |
| Código postal | Obligatorio, exactamente 5 caracteres |

Un cuerpo inválido en un endpoint con `@Valid` responde **400** con `ErrorResponse`. El campo `message` agrupa los errores de campo, por ejemplo `{password=La contraseña debe tener al menos 8 caracteres, email=Formato de email inválido}`.

## Errores

[GlobalExceptionHandler](src/main/java/com/api/exceptions/GlobalExceptionHandler.java) y la configuración de seguridad devuelven este JSON estándar (`ErrorResponse`):

```json
{
  "timestamp": "2026-11-21T18:00:00",
  "status": 404,
  "error": "Recurso no encontrado",
  "message": "Producto con id 99 no encontrado",
  "path": "/api/productos/99"
}
```

| Situación | HTTP | `error` |
|---|---|---|
| Validación de cuerpo (`@Valid`) | 400 | Error de Validación en los datos enviados |
| Regla de negocio / argumento inválido (`IllegalArgumentException`) | 400 | Solicitud incorrecta |
| Sin token o token inválido en ruta protegida (`AuthenticationEntryPoint`) | 401 | No autorizado |
| Login inválido o cuenta desactivada (`AuthController`) | 401 | Texto plano, fuera de `ErrorResponse` |
| Permisos insuficientes por RBAC o intento de acceso IDOR | 403 | Acceso denegado / Acceso prohibido |
| Producto, categoría, usuario, perfil o dirección no encontrado | 404 | Recurso no encontrado |
| Email duplicado en `POST /api/usuarios` | 409 | Conflicto - Email ya existente |
| El usuario ya tiene perfil | 409 | Conflicto - Perfil ya asignado |

## Caché

Redis está activo (`@EnableCaching` en [RedisConfig](src/main/java/com/api/config/RedisConfig.java)) con un TTL de 5 minutos por entrada:

| Operación | Caché |
|---|---|
| Listar productos | `listaProductos`, clave `todos` |
| Producto por id | `productos`, clave = id |
| Alta o edición de producto | Escribe/actualiza `productos` para ese id e invalida `listaProductos` |
| Borrado de producto | Invalida esa entrada de `productos` y `listaProductos` |
| Listar categorías | `listaCategorias`, clave `todas` |
| Categoría por id | `categorias`, clave = id |
| Alta de categoría | Invalida `listaCategorias` |
| Edición de categoría | Actualiza `categorias` para ese id e invalida `listaCategorias` |
| Borrado de categoría | Invalida esa entrada de `categorias` y `listaCategorias` |

## Datos de ejemplo

[data.sql](src/main/resources/data.sql) inserta, en cada arranque:

- 2 categorías: `Tecnología` y `Accesorios`.
- 15 productos distribuidos entre ambas categorías (portátiles, monitores, smartphones, periféricos, almacenamiento y audio).
- 2 usuarios de ejemplo: `admin@ecommerce.com` (ADMIN) y `cliente@ecommerce.com` (CLIENTE) con `enable = true`, sus perfiles y dos direcciones para el cliente.

Las contraseñas de estos usuarios en `data.sql` están en texto plano (`12345678`). Dado que el login compara contra un hash BCrypt, esas cuentas del script no sirven directamente para autenticarse; la vía funcional es registrar una cuenta nueva con `/api/v1/auth/register`, activarla y hacer login.

Como el esquema es `create-drop` y el script corre siempre, cualquier dato creado por la API desaparece al reiniciar el proceso.

## Estructura del proyecto

```text
e-commerce-api/
├── docker-compose.yml
├── pom.xml
├── mvnw / mvnw.cmd
└── src/main/
    ├── java/com/api/
    │   ├── ECommerceApiApplication.java
    │   ├── auth/            controller, dto, service (Auth y Email)
    │   ├── categoria/       controller, dto, mapper, model, repository, service
    │   ├── config/          OpenAPI y Redis
    │   ├── direccion/       controller, dto, mapper, model, repository, service
    │   ├── exceptions/      excepciones de dominio y GlobalExceptionHandler
    │   ├── perfil/          controller, dto, mapper, model, repository, service
    │   ├── producto/        controller, dto, mapper, model, repository, service
    │   ├── security/        filtro JWT, UserDetailsService, AuthorizationService y config
    │   └── usuario/         controller, dto, mapper, model (Usuario, Rol), repository, service
    └── resources/
        ├── application.properties
        └── data.sql
```
