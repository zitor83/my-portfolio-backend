# 🚀 My Portfolio Backend

Backend desarrollado con **Java 21 y Spring Boot 4** como proyecto técnico y demostrativo orientado al desarrollo Backend, APIs REST, persistencia, seguridad, testing e integración con IA.

> **Nota:** este repositorio es un proyecto técnico y demostrativo. No es el backend que actualmente sirve mi portfolio web principal, disponible en [jortiz.dev](https://jortiz.dev/).

---

## 🌐 Demo

* **Aplicación:** https://jortiz-backen-api.onrender.com
* **Swagger UI:** https://jortiz-backen-api.onrender.com/swagger-ui/index.html
* **Portfolio principal:** https://jortiz.dev/
* **Repositorio:** [GitHub](https://github.com/zitor83/my-portfolio-backend)

La aplicación está desplegada actualmente en **Render**. Al utilizar una infraestructura gratuita, el servicio puede suspenderse después de un periodo de inactividad y necesitar unos segundos para volver a estar disponible.

---

## 🎯 Objetivo

El proyecto nació como backend para gestionar dinámicamente los contenidos de un portfolio personal.

Además de servir contenido web mediante **Spring MVC + Thymeleaf**, incorpora una API REST para gestionar diferentes recursos y funcionalidades relacionadas con persistencia, seguridad, validación, testing e integración con servicios externos.

Actualmente se mantiene como un proyecto técnico que refleja diferentes conocimientos y tecnologías trabajadas durante mi formación y evolución como desarrollador Backend.

---

## 🏗️ Arquitectura

El proyecto utiliza una **arquitectura por capas convencional**, organizada principalmente en:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
PostgreSQL
```

La estructura principal incluye:

```text
controller/
├── web/
└── api/

service/
repository/
model/
dto/
mapper/
config/
exception/
```

El proyecto **no implementa Clean Architecture de forma estricta**, sino una arquitectura tradicional por capas.

Conviven dos tipos de interacción:

* **Aplicación web MVC** mediante Spring MVC y Thymeleaf.
* **API REST** mediante controladores REST.

---

## ✨ Funcionalidades

### Portfolio dinámico

Gestión de diferentes elementos del portfolio:

* Información personal.
* Experiencia profesional.
* Formación académica.
* Habilidades.
* Proyectos.

Estos contenidos pueden gestionarse desde la aplicación web mediante operaciones CRUD protegidas.

### Guestbook

Sistema de mensajes para el portfolio con:

* Validación de formularios.
* Honeypot para reducir spam automatizado.
* Moderación mediante IA.
* Estados `APPROVED`, `REJECTED` y `PENDING`.
* Publicación únicamente de mensajes aprobados.
* Paginación de mensajes.

La paginación utiliza `Pageable` y actualmente muestra **3 mensajes por página**.

### Gestión de imágenes

Los proyectos pueden incluir imágenes almacenadas mediante un servicio de almacenamiento local.

Los nombres de los archivos se generan utilizando UUID para evitar colisiones.

---

## 🔐 Seguridad

La seguridad se implementa mediante **Spring Security**.

### Aplicación web

* Login mediante formulario.
* Autenticación basada en sesión HTTP.
* Contraseñas protegidas mediante **BCrypt**.
* Logout con invalidación de sesión.
* Protección CSRF para la aplicación web.
* Operaciones de administración protegidas mediante autenticación.

### API REST

Las operaciones de lectura son públicas:

```text
GET /api/**
```

Las operaciones de escritura requieren autenticación:

```text
POST   /api/**
PUT    /api/**
DELETE /api/**
```

La API utiliza **HTTP Basic Authentication** para las operaciones protegidas.

La aplicación no utiliza actualmente una configuración estrictamente stateless mediante `SessionCreationPolicy.STATELESS`, ya que la misma configuración de seguridad soporta tanto la aplicación web basada en sesión como la API protegida mediante HTTP Basic.

---

## 🗄️ Persistencia

La aplicación utiliza **PostgreSQL** como base de datos.

La mayor parte de los repositorios utilizan:

* `JdbcTemplate`
* SQL manual.
* `RowMapper`.
* `GeneratedKeyHolder`.

El sistema de guestbook utiliza **Spring Data JDBC**.

La base de datos contiene tablas relacionadas con:

```text
personal_info
skills
educations
experiences
projects
users
guestbook_messages
```

La inicialización de la base de datos se realiza mediante:

```text
schema.sql
data.sql
```

El proyecto no utiliza actualmente JPA/Hibernate, Flyway ni Liquibase.

---

## 🤖 Integración con IA

El proyecto integra un servicio externo de IA para la moderación de mensajes del guestbook.

La integración se encuentra en:

```text
ModerationService
```

Se utiliza:

* `RestClient`
* API compatible con OpenAI de **Groq**
* Modelo `llama-3.1-8b-instant`

La clave de API se configura mediante:

```text
GROQ_API_KEY
```

La moderación se realiza antes de almacenar el mensaje.

El comportamiento es:

```text
APPROVED  → se almacena y publica
REJECTED  → no se almacena
PENDING   → se almacena pendiente de revisión
```

Si se produce un error durante la comunicación con el servicio de IA, el mensaje pasa a estado `PENDING`.

---

## 📡 API REST

La aplicación dispone de una API REST para diferentes recursos:

```text
/api/personal-info
/api/projects
/api/experience
/api/education
/api/skills
```

Las operaciones `GET` son públicas y las operaciones de modificación requieren autenticación.

La API está documentada mediante **OpenAPI 3.1** y **Springdoc OpenAPI 2.8.5**.

### Swagger UI

La documentación interactiva está disponible en:

https://jortiz-backen-api.onrender.com/swagger-ui/index.html

También se puede consultar el documento OpenAPI directamente:

https://jortiz-backen-api.onrender.com/v3/api-docs

---

## 🧪 Testing

El proyecto incluye tests utilizando:

* JUnit 5.
* Mockito.
* Spring Boot Test.

Actualmente existen tests unitarios y de integración para diferentes servicios.

La cobertura no es completa. Entre las áreas que no cuentan actualmente con una cobertura específica destacan:

* Controladores REST.
* Seguridad.
* Login/logout.
* Moderación mediante Groq.
* Guestbook.
* Subida de imágenes.
* Configuración OpenAPI/Swagger.

El proyecto no pretende presentar una cobertura de testing completa, sino reflejar el uso de diferentes estrategias de testing dentro del desarrollo Backend.

---

## 🐳 Docker

El proyecto incluye un `Dockerfile` multi-stage basado en:

* Maven.
* Java 21.
* Eclipse Temurin 21 Alpine.

La aplicación expone el puerto:

```text
8080
```

El repositorio **no contiene actualmente un archivo `docker-compose.yml`**.

---

## 🛠️ Tecnologías

### Backend

* Java 21
* Spring Boot 4.0.1
* Spring MVC
* Spring Security
* Spring Data JDBC
* Thymeleaf
* JdbcTemplate
* PostgreSQL
* Lombok

### API

* REST
* OpenAPI 3.1
* Springdoc OpenAPI 2.8.5
* Swagger UI

### IA

* Groq API
* `RestClient`
* LLM

### Testing

* JUnit 5
* Mockito
* Spring Boot Test

### DevOps / herramientas

* Docker
* Git
* GitHub
* GitHub Actions
* Render

---

## 🚀 Ejecución local

Para ejecutar el proyecto localmente es necesario configurar una base de datos PostgreSQL y las variables de entorno correspondientes.

Variables principales:

```text
DB_URL
DB_USER
DB_PASSWORD
GROQ_API_KEY
PORT
```

Las credenciales y claves utilizadas por la aplicación se configuran mediante variables de entorno y no se incluyen como valores de producción en la configuración principal del proyecto.

Una vez configuradas las variables, el proyecto puede ejecutarse mediante Maven:

```bash
./mvnw spring-boot:run
```

O utilizando el wrapper de Maven correspondiente al sistema operativo.

---

## ☁️ Despliegue

La versión pública actual de la aplicación está desplegada en **Render**.

El repositorio conserva elementos de una etapa anterior de despliegue mediante VPS, pero esa infraestructura ya no representa el despliegue público actual.

El repositorio conserva también un workflow de GitHub Actions correspondiente a una etapa anterior de despliegue mediante VPS; actualmente ese workflow no representa la infraestructura pública utilizada por la aplicación.

---

## 📌 Estado del proyecto

Este repositorio se mantiene como **proyecto técnico y demostrativo**.

Su objetivo actual es servir como reflejo de conocimientos y tecnologías trabajadas en Backend, incluyendo:

* Java.
* Spring Boot.
* Arquitectura por capas.
* APIs REST.
* Spring Security.
* PostgreSQL.
* JDBC.
* Testing.
* Docker.
* OpenAPI.
* Integración con IA.

No pretende representar necesariamente la arquitectura que utilizaría desde cero para un proyecto nuevo, sino documentar una etapa concreta de aprendizaje y evolución técnica.

---

## 👨‍💻 Autor

**José Antonio Ortiz Sánchez**

Backend Developer especializado en Java y Spring Boot.

* Portfolio: https://jortiz.dev/
* GitHub: https://github.com/zitor83
