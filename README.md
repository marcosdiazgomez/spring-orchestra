# API Orchestra

API REST para administrar usuarios (alta, consulta, modificación y baja), construida con Spring Boot y PostgreSQL.

## Tecnologías

| Componente | Versión |
| --- | --- |
| Java | 25 |
| Spring Boot (Web MVC, Data JPA, Validation, Actuator) | 4.2.1 |
| PostgreSQL (Docker) | 18 |
| springdoc-openapi (Swagger UI) | 3.3.1 |
| Maven (incluido con el wrapper `mvnw`) | 3.10.2 |

También usa Lombok y, en desarrollo, Spring Boot DevTools.

## Requisitos

- JDK 25
- Docker con Docker Compose
- Git

No hace falta instalar Maven: `mvnw` lo descarga la primera vez.

## Cómo correr el proyecto

1. Clona el repositorio:

   ```bash
   git clone https://github.com/marcosdiazgomez/spring-orchestra.git
   cd spring-orchestra
   ```

2. Crea tu archivo `.env` y cambia el valor de `DB_PASSWORD`:

   ```bash
   cp .env.example .env
   ```

3. Levanta PostgreSQL y espera a que esté listo:

   ```bash
   docker compose up -d --wait
   ```

4. Inicia la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

   En Windows usa `mvnw.cmd spring-boot:run`.

5. Comprueba que responde:

   ```bash
   curl http://localhost:8080/actuator/health
   ```

La API queda en `http://localhost:8080` y Swagger UI en <http://localhost:8080/swagger-ui.html>.

Para detener la base de datos usa `docker compose down`. Los datos se conservan en un volumen; `docker compose down -v` también los **borra**.

## Configuración

La aplicación y Docker Compose leen estas variables de `.env`. Las variables de entorno del sistema tienen prioridad.

| Variable | Descripción | Si no se define | En `.env.example` |
| --- | --- | --- | --- |
| `DB_HOST` | Host de PostgreSQL | `localhost` | `localhost` |
| `DB_PORT` | Puerto de PostgreSQL | `5432` | `5432` |
| `DB_NAME` | Nombre de la base de datos | Obligatoria | `orchestra` |
| `DB_USER` | Usuario de la base de datos | Obligatoria | `orchestra` |
| `DB_PASSWORD` | Contraseña de la base de datos | Obligatoria | `change-me` |
| `DB_DDL_AUTO` | Gestión del esquema por Hibernate | `none` | `update` |
| `SWAGGER_ENABLED` | Activa Swagger UI y `/v3/api-docs` | `false` | `true` |
| `HEALTH_DETAILS` | Detalle de `/actuator/health` | `never` | `always` |

- `.env` está en `.gitignore`: no lo subas al repositorio.
- Las tres últimas variables de `.env.example` son solo para desarrollo.
- Con `DB_DDL_AUTO=none` la tabla `usuarios` no se crea sola y debe existir previamente.
- PostgreSQL solo aplica `DB_NAME`, `DB_USER` y `DB_PASSWORD` al crear el volumen. Si los cambias después, hay que recrearlo o modificarlos en la base.

## API

Ruta base: `/api/v1/usuarios`

| Método | Ruta | Descripción | Éxito | Errores |
| --- | --- | --- | --- | --- |
| `GET` | `/api/v1/usuarios` | Listar usuarios por páginas | `200` | `400` |
| `GET` | `/api/v1/usuarios/{id}` | Obtener un usuario | `200` | `400`, `404` |
| `POST` | `/api/v1/usuarios` | Crear un usuario | `201` | `400` |
| `PUT` | `/api/v1/usuarios/{id}` | Reemplazar los datos de un usuario | `200` | `400`, `404` |
| `DELETE` | `/api/v1/usuarios/{id}` | Eliminar un usuario | `204` | `400`, `404` |

El listado acepta `page` (desde 0), `size` (20 por defecto) y `sort` (`id` por defecto), por ejemplo `?page=0&size=10&sort=nombre,asc`.

La API no tiene autenticación.

### Campos del usuario

| Campo | Tipo | Obligatorio | Reglas |
| --- | --- | --- | --- |
| `nombre` | texto | Sí | Máximo 255 caracteres |
| `edad` | entero | No | De 0 a 150 |
| `empresa` | texto | No | Máximo 255 caracteres |
| `direccion` | texto | No | Máximo 255 caracteres |
| `telefono` | texto | No | Máximo 255 caracteres |
| `email` | texto | Sí | Formato de correo, máximo 255 caracteres |
| `fechaNacimiento` | fecha (`AAAA-MM-DD`) | Sí | Anterior a hoy |

`fechaNacimiento` solo se guarda al crear. En el `PUT` también es obligatoria, pero se conserva la fecha original.

### Ejemplo

```bash
curl -i -X POST http://localhost:8080/api/v1/usuarios \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Ana López",
    "edad": 30,
    "empresa": "Orchestra",
    "direccion": "Av. Reforma 100, CDMX",
    "telefono": "5512345678",
    "email": "ana@example.com",
    "fechaNacimiento": "1995-04-20"
  }'
```

Devuelve `201` con el usuario creado, incluido su `id`, y su URL en la cabecera `Location`.

### Errores

Los errores usan el formato Problem Details (RFC 9457). Los de validación indican cada campo no válido en `errors`:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Los datos enviados no son válidos",
  "errors": [
    {
      "campo": "email",
      "mensaje": "debe ser una dirección de correo electrónico con formato correcto"
    }
  ]
}
```

El idioma de `mensaje` depende de la cabecera `Accept-Language` o, si no se envía, del idioma del servidor.

## Monitoreo

| Ruta | Contenido |
| --- | --- |
| `/actuator/health` | Estado de la aplicación |
| `/actuator/health/liveness` y `/actuator/health/readiness` | Sondas de vida y disponibilidad |
| `/actuator/info` | Datos del build y de Java |
| `/actuator/metrics` | Métricas |

## Pruebas

Necesitan PostgreSQL levantado y el archivo `.env` configurado (pasos 2 y 3). Usan esa misma base de datos, pero cada prueba revierte sus cambios.

```bash
./mvnw test
```

## Empaquetado

```bash
./mvnw clean package
java -jar target/api-orchestra-0.0.1-SNAPSHOT.jar
```

`package` también ejecuta las pruebas. El jar lee `.env` del directorio desde el que se ejecuta; fuera de desarrollo, usa variables de entorno.

## Estructura

```text
src/main/java/com/orchestra/mx/
├── config/       Configuración de OpenAPI
├── controller/   Endpoints REST
├── dto/          Datos de entrada y salida
├── entity/       Entidades JPA
├── exception/    Excepciones y manejo de errores
├── repository/   Acceso a datos
└── service/      Lógica de negocio
```
