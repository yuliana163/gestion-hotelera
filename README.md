# Sistema de gestión hotelera

Proyecto académico de Desarrollo de Aplicaciones Web. Es una aplicación para consultar hoteles y habitaciones, hacer reservas y gestionar los usuarios y el catálogo desde la parte de administración.

## Funcionalidades

- Consulta de hoteles y habitaciones, con filtros en el catálogo.
- Registro e inicio de sesión de usuarios.
- Comprobación de disponibilidad, cálculo del precio y creación de reservas.
- Consulta del historial de reservas.
- Gestión de hoteles, habitaciones, administradores y estados de las reservas.
- Control de acceso según el rol (cliente o administrador) y contraseñas protegidas mediante hash BCrypt.
- Almacenamiento de datos en PostgreSQL con Spring Data JPA.

La parte principal de la web utiliza Thymeleaf. También hay un catálogo en Angular conectado a la API REST para mostrar las habitaciones activas.

## Tecnologías

- Java 17 o superior, Spring Boot, Spring Security y Spring Data JPA.
- PostgreSQL.
- Thymeleaf, HTML y CSS.
- Angular y TypeScript.
- Maven, npm y Docker Compose (opcional, para la base de datos).

## Cómo ejecutar el proyecto

Para iniciar la versión completa necesitas Java, Node.js (compatible con Angular 22) y PostgreSQL. Puedes usar Docker Desktop para arrancar PostgreSQL sin instalarlo por separado.

### 1. Base de datos

Abre una terminal PowerShell en la carpeta principal del proyecto. Define tus propias contraseñas (sustituye los textos entre comillas):

```powershell
$env:DB_USER = "hotel"
$env:DB_PASSWORD = "TU_CONTRASEÑA_DE_POSTGRESQL"
$env:HOTEL_ADMIN_EMAIL = "admin@hotel.test"
$env:HOTEL_ADMIN_PASSWORD = "TU_CONTRASEÑA_DE_ADMINISTRADOR"
docker compose up -d --wait
```

Si ya tienes PostgreSQL instalado, puedes crear una base de datos llamada `gestionhotelera` y un usuario con permisos sobre ella en lugar de utilizar Docker. Configura `DB_USER` y `DB_PASSWORD` con tus datos. Si tu servidor utiliza el puerto 5432, añade:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/gestionhotelera"
```

No subas tus contraseñas a GitHub. Las variables de entorno se definen en la terminal, no en el código.

### 2. Backend

En la misma terminal, desde la raíz:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

En Linux o macOS se utiliza `./mvnw spring-boot:run`, definiendo las variables de entorno con `export`.

La aplicación principal se abre en [http://localhost:8080](http://localhost:8080). Al arrancar por primera vez, se crean las tablas, un administrador con los datos configurados y dos hoteles de ejemplo con sus habitaciones. Los clientes pueden registrarse desde la propia web.

### 3. Frontend Angular

Abre otra terminal en la raíz y ejecuta:

```powershell
cd frontend
npm ci
npm start
```

El catálogo Angular se abre en [http://localhost:4200](http://localhost:4200). Se conecta al backend, por lo que este debe estar iniciado.

### 4. Pruebas

Para ejecutar la prueba de persistencia con H2 (solo en el entorno de pruebas):

```powershell
cd backend
.\mvnw.cmd test
```

Para las pruebas del catálogo Angular:

```powershell
cd frontend
npm test -- --watch=false
```

## Estructura

- `backend/`: modelos, repositorios, servicios, controladores, seguridad y páginas Thymeleaf.
- `frontend/`: catálogo de habitaciones en Angular.
- `compose.yaml`: configuración de PostgreSQL para desarrollo local.

El proyecto está pensado para desarrollo y aprendizaje en local, no para desplegarlo directamente en producción.
