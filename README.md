# Laboratorio 6

Autor: Bellido Chambi Rony Widmer

## Descripcion

Proyecto Java con Spring Boot para gestionar productos mediante una API REST. El laboratorio implementa persistencia con MySQL, validaciones con DTO, manejo global de errores, auditoria con AOP y control basico de usuario y rol mediante headers HTTP.

## Base de datos

La base de datos configurada para el proyecto es:

```text
laboratorio_api
```

Configuracion principal:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/laboratorio_api?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Si la base de datos no existe en phpMyAdmin, crearla con:

```sql
CREATE DATABASE laboratorio_api;
```

## Tabla de auditoria

Se implemento la tabla `auditoria_log` para registrar las acciones realizadas sobre productos.

```sql
CREATE TABLE auditoria_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  accion VARCHAR(50),
  metodo VARCHAR(100),
  fecha TIMESTAMP,
  detalle VARCHAR(255),
  usuario VARCHAR(100)
);
```

Si la tabla ya existia sin el campo `usuario`, ejecutar:

```sql
ALTER TABLE auditoria_log ADD usuario VARCHAR(100);
```

## Tecnologias usadas

- Java 25
- Spring Boot 4
- Spring Web
- Spring Data JPA
- Spring AOP
- Jakarta Validation
- MySQL
- H2 para pruebas
- Maven

## Funcionalidades implementadas

- CRUD de productos.
- Busqueda de productos por nombre.
- Validacion de datos usando `ProductoDTO`.
- Manejo global de errores con `GlobalExceptionHandler`.
- Auditoria con AOP para crear, listar, actualizar y eliminar.
- Registro de errores en la tabla `auditoria_log`.
- Validacion de usuario y rol mediante headers.
- Respuestas HTTP `401 Unauthorized` y `403 Forbidden`.

## Entidades principales

### Producto

Campos principales:

```java
private Long id;
private String nombre;
private String categoria;
private double precio;
private int stock;
```

### AuditoriaLog

Campos principales:

```java
private Long id;
private String accion;
private String metodo;
private LocalDateTime fecha;
private String detalle;
private String usuario;
```

## AOP implementado

### LoggingAspect

Muestra mensajes en consola antes y despues de ejecutar metodos del servicio de productos.

### AuditoriaAspect

Registra eventos en base de datos:

- `CREAR`: cuando se registra un producto.
- `LISTAR`: cuando se listan productos, incluyendo cantidad de registros.
- `ACTUALIZAR`: cuando se actualiza un producto, incluyendo el ID.
- `ELIMINAR`: cuando se elimina un producto, incluyendo el ID.

Tambien valida permisos usando los headers `Usuario` y `Rol`.

### ErrorAspect

Captura errores de los metodos del servicio y los registra en la tabla `auditoria_log`.

## Usuarios y roles

Usuarios definidos:

| Usuario | Rol |
| --- | --- |
| Ricardo | ADMIN |
| Ana | USER |
| Luis | USER |

Permisos:

| Metodo | Endpoint | Roles permitidos |
| --- | --- | --- |
| GET | `/api/productos` | ADMIN, USER |
| POST | `/api/productos` | ADMIN |
| PUT | `/api/productos/{id}` | ADMIN |
| DELETE | `/api/productos/{id}` | ADMIN |

Headers requeridos en Postman:

```text
Usuario: Ricardo
Rol: ADMIN
```

Para listar tambien se puede usar:

```text
Usuario: Ana
Rol: USER
```

## Endpoints

URL base:

```text
http://localhost:8080/api/productos
```

### Listar productos

```http
GET /api/productos
```

### Obtener producto por ID

```http
GET /api/productos/{id}
```

### Crear producto

```http
POST /api/productos
```

Body:

```json
{
  "nombre": "disco duro",
  "categoria": "Tecnologia",
  "precio": 2500,
  "stock": 10
}
```

### Actualizar producto

```http
PUT /api/productos/{id}
```

Body:

```json
{
  "nombre": "disco duro SSD",
  "categoria": "Tecnologia",
  "precio": 2800,
  "stock": 8
}
```

### Eliminar producto

```http
DELETE /api/productos/{id}
```

### Buscar por nombre

```http
GET /api/productos/buscar?nombre=disco
```

## Respuestas esperadas

Si no se envian los headers `Usuario` y `Rol`:

```text
Debe enviar Usuario y Rol
```

Si el usuario o rol no coincide:

```text
No tiene permisos
```

Si el rol no tiene acceso:

```text
Acceso denegado
```

Si se elimina correctamente:

```text
Eliminado correctamente
```

## Como ejecutar

Ejecutar la aplicacion:

```powershell
.\mvnw.cmd spring-boot:run
```

Ejecutar pruebas:

```powershell
.\mvnw.cmd test
```

## Verificar auditoria

En phpMyAdmin o MySQL ejecutar:

```sql
USE laboratorio_api;
SELECT * FROM auditoria_log;
```

Cada operacion realizada desde Postman debe generar un registro en la tabla `auditoria_log`.
