# Blog API

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.4-6DB33F?style=flat&logo=springboot&logoColor=white)
![Spring Web](https://img.shields.io/badge/Spring_Web-6DB33F?style=flat&logo=spring&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat&logo=spring&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=flat&logo=hibernate&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat&logo=springsecurity&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=flat&logo=jsonwebtokens&logoColor=white)

![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat&logo=mysql&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?&logo=postgresql&logoColor=white)
![H2](https://img.shields.io/badge/H2-102C54?&logo=h2&logoColor=white)

![Gradle](https://img.shields.io/badge/Gradle-02303A?&logo=gradle&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=flat&logo=junit5&logoColor=white)
![Mockito](https://img.shields.io/badge/Mockito-78A641?style=flat&logo=mockito&logoColor=white)
![JaCoCo](https://img.shields.io/badge/JaCoCo-EF7C00?style=flat&logo=java&logoColor=white)

![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=flat&logo=swagger&logoColor=black)
![OpenAPI](https://img.shields.io/badge/OpenAPI-6BA539?style=flat&logo=openapiinitiative&logoColor=white)

![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat&logo=docker&logoColor=white)
![Docker Compose](https://img.shields.io/badge/Docker_Compose-2496ED?style=flat&logo=docker&logoColor=white)

![Google Gemini](https://img.shields.io/badge/Google_Gemini-8E75B2?style=flat&logo=googlegemini&logoColor=white)

API REST para una aplicación de blog desarrollada con **Java 21 y Spring Boot**. Permite administrar usuarios, publicaciones, categorías y comentarios, incorporando autenticación mediante JWT y una funcionalidad de generación de descripciones utilizando inteligencia artificial.

El proyecto utiliza una arquitectura hexagonal para desacoplar la lógica de negocio de los detalles de infraestructura y facilitar la incorporación de nuevas funcionalidades.

## Tecnologías utilizadas

- **Java 21**
- **Spring Boot 3.5.4**
- Spring Web
- Spring Data JPA / Hibernate
- Spring Security
- JSON Web Tokens (JWT)
- MySQL
- PostgreSQL
- H2 para pruebas
- Gradle
- JUnit 5
- Mockito
- JaCoCo
- Swagger / OpenAPI
- Docker y Docker Compose
- Google Gemini API

## Arquitectura

El proyecto sigue los principios de la arquitectura hexagonal (Ports and Adapters).

La lógica de negocio se encuentra aislada de los mecanismos externos, como la API REST, la persistencia y los proveedores de inteligencia artificial.

### Estructura del proyecto

```text
src/main/java/com/cale/demo/
│
├── application/
│   ├── excepciones/
│   ├── pagination/
│   ├── port/
│   │   ├── in/
│   │   │   ├── auth/
│   │   │   ├── categoria/
│   │   │   ├── comentario/
│   │   │   ├── post/
│   │   │   └── usuario/
│   │   │
│   │   └── out/
│   │       ├── auth/
│   │       ├── categoria/
│   │       ├── comentario/
│   │       ├── ia/
│   │       ├── post/
│   │       └── usuario/
│   │
│   └── service/
│       ├── auth/
│       ├── categoria/
│       ├── comentario/
│       ├── post/
│       └── usuario/
│
├── domain/
│   ├── Categoria.java
│   ├── Comentario.java
│   ├── Post.java
│   ├── Rol.java
│   └── Usuario.java
│
└── infrastructure/
    ├── adapter/
    │   ├── in/
    │   │   ├── security/
    │   │   └── web/
    │   │       ├── controller/
    │   │       ├── dto/
    │   │       ├── exception/
    │   │       └── mapper/
    │   │
    │   └── out/
    │       ├── ia/
    │       ├── repositories/
    │       └── ...
    │
    ├── config/
    ├── documentation/
    ├── persistence/
    │   └── entity/
    └── security/
```

*La estructura muestra la organización por responsabilidades; algunos adaptadores y controladores se encuentran directamente dentro de sus respectivos paquetes.*

### Responsabilidades

- **Domain:** contiene los modelos y conceptos principales del negocio. No depende de Spring ni de tecnologías de infraestructura.
- **Application:** contiene los casos de uso y los puertos de entrada y salida. Coordina las operaciones de la aplicación.
- **Infrastructure:** contiene los adaptadores que conectan la aplicación con el exterior, como controladores REST, persistencia, seguridad y proveedores externos.

### Flujo de una operación

```text
Cliente HTTP
    |
    v
Controller
    |
    v
Puerto de entrada (UseCase)
    |
    v
Servicio / Caso de uso
    |
    v
Puerto de salida
    |
    v
Adaptador
    |
    v
Base de datos o servicio externo
```

## Funcionalidades

### Usuarios y autenticación

- Registro de usuarios.
- Inicio de sesión.
- Autenticación mediante JWT.
- Protección de endpoints mediante Spring Security.
- Control de acceso según roles.

### Publicaciones

- Crear publicaciones.
- Consultar publicaciones.
- Consultar una publicación por ID.
- Actualizar publicaciones.
- Eliminar publicaciones.
- Asociar categorías a publicaciones.

### Categorías

- Administración de categorías.
- Asociación de categorías con publicaciones.

### Comentarios

- Crear comentarios asociados a publicaciones.
- Consultar comentarios de una publicación.
- Eliminar comentarios según las operaciones implementadas.

### Inteligencia artificial

Integración con Google Gemini para generar descripciones de publicaciones a partir de un título.

La funcionalidad recibe un título y devuelve una descripción en español de hasta 50 palabras.

El contenido generado se devuelve al cliente para que el usuario pueda revisarlo y decidir si desea utilizarlo. No se guarda automáticamente en la base de datos ni modifica una publicación existente.

La integración está desacoplada mediante un puerto de salida (`GeneradorIAPort`) y un adaptador (`GeminiAdapter`), permitiendo cambiar el proveedor de IA sin modificar el caso de uso.

## Endpoints principales

La documentación completa de los endpoints se encuentra disponible mediante Swagger.

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/auth/register` | Registrar un usuario |
| POST | `/auth/login` | Iniciar sesión |
| GET | `/post` | Consultar publicaciones |
| POST | `/post/generar-descripcion` | Generar una descripción mediante IA |

Los demás endpoints de publicaciones, categorías y comentarios pueden consultarse en Swagger.

## Documentación API

Con la aplicación en ejecución:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI: `http://localhost:8080/v3/api-docs`

![Swagger](images/swaggerBlog.png)

## Configuración y ejecución local

### Requisitos

- JDK 21.
- Gradle (el proyecto incluye Gradle Wrapper).
- MySQL.
- Una API Key de Gemini únicamente si se desea utilizar la funcionalidad de generación de descripciones.

### Base de datos

La configuración local utiliza MySQL.

Antes de iniciar la aplicación, es necesario contar con una base de datos y configurar las credenciales correspondientes en `application.properties`.

Las tablas son administradas mediante Hibernate con la configuración local del proyecto.

### Variables de entorno

La aplicación utiliza variables de entorno para los datos sensibles.

Para la autenticación:

```bash
export JWT_SECRET="tu_clave_secreta"
```

Para habilitar la integración con Gemini:

```bash
export GEMINI_API_KEY="tu_api_key"
```

La API Key de Gemini es opcional para iniciar la aplicación. Si no está configurada, el resto de las funcionalidades puede utilizarse normalmente, pero las solicitudes de generación de descripciones no estarán disponibles.

La clave de Gemini debe mantenerse en el backend y nunca exponerse en el frontend ni subirse al repositorio.

### Ejecutar la aplicación

Desde la raíz del proyecto:

```bash
./gradlew bootRun
```

La aplicación se conectará a la base de datos MySQL configurada para la ejecución local.

### Ejecutar pruebas

```bash
./gradlew clean test
```

Para generar el informe de cobertura:

```bash
./gradlew jacocoTestReport
```

El informe HTML se genera en:

```text
build/reports/jacoco/test/html/index.html
```

## Ejecución con Docker

El proyecto incluye Dockerfile y Docker Compose para levantar la API junto con una instancia de MySQL.

### Requisitos

- Docker.
- Docker Compose.

### Configuración

Crear un archivo `.env` en la raíz del proyecto:

```env
JWT_SECRET=una_clave_secreta_para_desarrollo
```

Para habilitar Gemini dentro del contenedor, también se debe agregar:

```env
GEMINI_API_KEY=tu_api_key
```

Y agregar la siguiente variable al servicio `blog-api` dentro de `docker-compose.yml`:

```yaml
GEMINI_API_KEY: ${GEMINI_API_KEY}
```

La integración con Gemini es opcional.

### Levantar los servicios

```bash
docker compose up -d --build
```

Verificar el estado de los contenedores:

```bash
docker compose ps
```

Consultar los logs de la API:

```bash
docker compose logs -f blog-api
```

Para detener los servicios:

```bash
docker compose down
```

**Importante:** Docker Compose utiliza una instancia de MySQL independiente de la base de datos MySQL local. Por lo tanto, los usuarios existentes en la base local no estarán disponibles dentro del contenedor.

Al levantar Docker localmente, es necesario registrar un usuario antes de iniciar sesión. El contenedor no incluye usuarios ni datos de demostración precargados.

El archivo `docker-compose.yml` actual no declara un volumen nombrado para MySQL. Por lo tanto, no debe asumirse que los datos persistirán al eliminar los contenedores y sus volúmenes asociados.

## Integración continua (GitHub Actions)

El repositorio cuenta con un workflow de GitHub Actions que ejecuta verificaciones automáticas ante cambios en las ramas configuradas.

El workflow contiene dos trabajos principales:

### 1. Build y pruebas

- Descarga el código del repositorio.
- Configura Java 21.
- Ejecuta:

```bash
./gradlew clean check
```

- Genera y publica el archivo JAR como artefacto del workflow.

### 2. Integración con Docker

Una vez finalizado correctamente el trabajo anterior:

- Construye la imagen de Docker.
- Levanta la API y MySQL mediante Docker Compose.
- Espera a que la documentación OpenAPI esté disponible.
- Registra un usuario de demostración.
- Realiza el inicio de sesión.
- Obtiene el JWT generado.
- Comprueba que el endpoint protegido `/post` devuelve `403` cuando no se envía un token.
- Comprueba que el mismo endpoint devuelve `200` cuando se envía un JWT válido.
- Finalmente, detiene los contenedores.

El usuario de demostración se crea durante la ejecución del workflow, no está precargado en la base de datos ni en la configuración de Docker Compose.

Credenciales utilizadas por el workflow:

```text
Email: demo@cale.com
Password: demo1234
```

Estas credenciales son exclusivamente para las pruebas de integración del workflow.

## Configuración de entornos

El proyecto contempla diferentes configuraciones para los entornos de ejecución:

| Archivo | Uso |
|---|---|
| `application.properties` | Configuración local con MySQL |
| `application-postgres.properties` | Configuración con PostgreSQL |
| `application-prod.properties` | Configuración de producción |
| `application-supabase.properties` | Configuración para pruebas con Supabase |

Las credenciales y claves sensibles deben configurarse mediante variables de entorno y no deben publicarse en el repositorio.

## Próximas mejoras

- Ampliar las funcionalidades basadas en inteligencia artificial.
- Incorporar nuevos casos de uso que aprovechen el proveedor de IA.
- Continuar mejorando la arquitectura y el desacoplamiento de componentes.
- Ampliar las pruebas automatizadas de las funcionalidades.

---

**Proyecto:** Cale  
**Tecnología principal:** Java 21 + Spring Boot  
**Arquitectura:** Hexagonal (Ports and Adapters)