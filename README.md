# 💈 Wavu Backend — Engine & REST API de Gestión de Reservas

[![Java](https://img.shields.io/badge/Java-17-orange.svg?style=flat-square&logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4%2B-6DB33F.svg?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15%2B-4169E1.svg?style=flat-square&logo=postgresql)](https://www.postgresql.org/)
[![Flyway](https://img.shields.io/badge/Flyway-Migration-CC0200.svg?style=flat-square&logo=flyway)](https://flywaydb.org/)
[![JWT Auth](https://img.shields.io/badge/Security-Spring%20Security%20%2B%20JWT-000000.svg?style=flat-square&logo=jsonwebtokens)](https://jwt.io/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square)]()

> **Wavu Backend** es un motor de reservas y gestión de citas multi-negocio (barberías, centros de estética, consultorios) de alto rendimiento construido en **Java 17** y **Spring Boot**. Diseñado con arquitectura limpia por capas (*Package-by-Feature / Layered Architecture*), seguridad basada en **Spring Security 6 + JWT**, y control estricto de concurrencia a nivel de base de datos PostgreSQL utilizando la extensión `btree_gist` para prevenir doble reserva (*double-booking*) en entornos concurrentes.

---

## 🚀 Características Principales (Key Features)

- 🏢 **Arquitectura Multi-tenant / Multi-negocio**: Aislamiento estricto de datos por negocio (`business_id`), permitiendo que cada establecimiento gestione sus propios profesionales, servicios, clientes y reservas.
- ⚡ **Motor Calculador de Disponibilidad (`AvailabilityService`)**: Generación dinámica de franjas horarias (*slots*) basada en:
  - Horarios recurrentes semanales por profesional (`WorkSchedule`).
  - Excepciones y feriados puntuales (`ScheduleException`).
  - Duración variable del servicio contratado.
  - Evaluación y descarte automático de solapamientos con reservas activas.
- 🛡️ **Control Anti-Doble Reserva a Nivel de Base de Datos**: Constraint estricto en PostgreSQL usando `EXCLUDE USING gist` con `tsrange` para garantizar integridad física y atómica ante condiciones de carrera (*race conditions*).
- 🔒 **Seguridad y Autenticación Stateless (JWT)**:
  - Autenticación basada en JSON Web Tokens (JJWT `0.12.6`).
  - Control de acceso basado en Roles (`SUPER_ADMIN`, `ADMIN`, `PROFESIONAL`).
  - Extracción contextual del usuario autenticado mediante `UsuarioActualProvider`.
- 🗄️ **Migraciones Automatizadas con Flyway**: Control de versiones de esquema de base de datos relacional integrable y libre de errores.
- 📐 **Arquitectura Limpia & Pattern DTO**: Mapeo estricto mediante Mappers dedicados, separando entidades de persistencia de las peticiones/respuestas HTTP.

---

## 🏛️ Arquitectura del Sistema (System Architecture)

### Estructura de Paquetes (Package-by-Feature)

```text
com.encodev.reservaswavu
├── booking/               # Gestión de reservas, cálculo de disponibilidad y slots
├── business/              # Administración de negocios / barberías
├── client/                # Gestión de clientes por negocio
├── horario/               # Horarios semanales (WorkSchedule) y Excepciones (ScheduleException)
├── professional/          # Profesionales / barberos
├── servicio/              # Catálogo de servicios ofrecidos (duración, precio)
├── usuario/               # Gestión de usuarios, roles y autenticación JWT (AuthController)
└── shared/                # Configuraciones globales
    ├── config/            # Beans globales (PasswordEncoder, etc.)
    ├── exception/         # GlobalExceptionHandler y excepciones personalizadas
    └── security/          # Spring Security Filter Chain, JwtService, UsuarioActualProvider
```

### Flujo de Datos y Capas (Layer Architecture)

```mermaid
graph TD
    Client[Cliente / Frontend] -->|HTTP Request + JWT| Controller[REST Controllers]
    Controller -->|DTOs + Validation @Valid| Service[Services Interface & Impl]
    Service -->|Entities & Mappers| Repository[Spring Data JPA Repositories]
    Repository -->|SQL / JPA Queries| DB[(PostgreSQL Database)]
    DB -->|GIST Constraint Check| DB
```

---

## 🗄️ Modelo de Entidades y Base de Datos (Data Model)

```mermaid
erDiagram
    BUSINESS ||--o{ PROFESSIONAL : tiene
    BUSINESS ||--o{ SERVICE : ofrece
    BUSINESS ||--o{ CLIENT : gestiona
    BUSINESS ||--o{ USUARIO : administra
    PROFESSIONAL ||--o{ WORK_SCHEDULE : define
    PROFESSIONAL ||--o{ SCHEDULE_EXCEPTION : registra
    PROFESSIONAL }|--|{ SERVICE : realiza
    CLIENT ||--o{ BOOKING : solicita
    PROFESSIONAL ||--o{ BOOKING : atiende
    SERVICE ||--o{ BOOKING : incluye

    BUSINESS {
        bigint id PK
        varchar nombre
        varchar telefono_whatsapp
        varchar zona_horaria
        boolean activo
    }

    PROFESSIONAL {
        bigint id PK
        bigint business_id FK
        varchar nombre
        boolean activo
    }

    SERVICE {
        bigint id PK
        bigint business_id FK
        varchar nombre
        integer duracion_minutos
        numeric precio
    }

    BOOKING {
        bigint id PK
        bigint business_id FK
        bigint professional_id FK
        bigint service_id FK
        bigint client_id FK
        timestamp fecha_hora_inicio
        timestamp fecha_hora_fin
        enum estado
        enum canal_origen
    }
```

### 🧠 Prevención Anti-Doble Reserva (PostgreSQL EXCLUDE Constraint)

A diferencia de aplicaciones convencionales que confían únicamente en validaciones en capa de aplicación (susceptibles a *race conditions* bajo alta concurrencia), **Wavu** delega la garantía absoluta a PostgreSQL mediante un constraint `EXCLUDE`:

```sql
CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE booking ADD CONSTRAINT no_overlap_professional 
EXCLUDE USING gist (
    professional_id WITH =,
    tsrange(fecha_hora_inicio, fecha_hora_fin) WITH &&
) WHERE (estado <> 'CANCELADA');
```

> **Explicación Técnica**: Si dos transacciones simultáneas intentan insertar un turno solapado para el mismo profesional, la base de datos abortará atómicamente la segunda transacción, asegurando integridad total sin depender de bloqueos pesados a nivel de aplicación.

---

## ⚙️ Motor de Disponibilidad (`AvailabilityService`)

El algoritmo de cálculo de horarios disponibles opera en 4 fases principales:
1. **Verificación de Excepciones (`ScheduleException`)**: Consulta si la fecha solicitada tiene un bloqueo completo (día libre) o un horario personalizado (*custom*).
2. **Horario Semanal Recurrente (`WorkSchedule`)**: Si no hay excepción, determina la jornada laboral correspondiente al día de la semana (`LUN`, `MAR`, etc.).
3. **Filtro de Reservas Activas**: Recupera todas las reservas en estado no cancelado para el profesional en la fecha indicada.
4. **Generación de Slots**: Recorre la jornada en intervalos de 30 minutos probando si un bloque de duración `duracion_minutos` interseca con alguna reserva activa.

---

## 🔌 Documentación de Endpoints REST (API Reference)

### 🔑 Autenticación (`/api/auth`)
| Método | Endpoint | Descripción | Roles Requeridos |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Iniciar sesión y obtener JWT Token | Público |

---

### 📅 Reservas y Disponibilidad (`/api/bookings`)
| Método | Endpoint | Descripción | Roles Requeridos |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/bookings` | Crear una nueva reserva | `ADMIN`, `PROFESIONAL` |
| `GET` | `/api/bookings` | Listar reservas del negocio del usuario autenticado | `ADMIN`, `PROFESIONAL` |
| `GET` | `/api/bookings/disponibilidad` | Consultar horas disponibles (`professionalId`, `fecha`, `servicioId`) | `ADMIN`, `PROFESIONAL` |
| `PATCH` | `/api/bookings/{id}/cancelar` | Cancelar una reserva existente | `ADMIN`, `PROFESIONAL` |

---

### 👤 Clientes (`/api/clients`)
| Método | Endpoint | Descripción | Roles Requeridos |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/clients` | Registrar nuevo cliente | `ADMIN`, `PROFESIONAL` |
| `GET` | `/api/clients` | Listar clientes del negocio actual | `ADMIN`, `PROFESIONAL` |

---

### 🗓️ Horarios y Excepciones (`/api/horarios` & `/api/excepciones-horario`)
| Método | Endpoint | Descripción | Roles Requeridos |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/horarios` | Registrar horario recurrente semanal | `ADMIN` |
| `GET` | `/api/horarios/profesional/{id}` | Listar horarios de un profesional | `ADMIN`, `PROFESIONAL` |
| `POST` | `/api/excepciones-horario` | Crear excepción/bloqueo de horario | `ADMIN` |
| `GET` | `/api/excepciones-horario/profesional/{id}` | Listar excepciones de un profesional | `ADMIN`, `PROFESIONAL` |

---

### 💈 Negocio, Profesionales y Servicios (`/api/businesses`, `/api/professionals`, `/api/servicios`)
| Método | Endpoint | Descripción | Roles Requeridos |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/businesses` | Crear un nuevo negocio | `SUPER_ADMIN` |
| `GET` | `/api/businesses` | Listar todos los negocios | `SUPER_ADMIN` |
| `POST` | `/api/professionals` | Crear un profesional | `ADMIN` |
| `GET` | `/api/professionals` | Listar profesionales de mi negocio | `ADMIN`, `PROFESIONAL` |
| `POST` | `/api/servicios` | Crear un servicio | `ADMIN` |
| `GET` | `/api/servicios` | Listar servicios de mi negocio | `ADMIN`, `PROFESIONAL` |

---

## 🛠️ Tecnologías y Herramientas (Tech Stack)

- **Lenguaje**: Java 17 (LTS)
- **Framework Core**: Spring Boot 3.4+ / 4.x
- **Seguridad**: Spring Security + JJWT `0.12.6` + BCrypt
- **ORM & Data**: Spring Data JPA / Hibernate
- **Base de Datos**: PostgreSQL 15+ (con extensión `btree_gist`)
- **Migraciones**: Flyway DB
- **Herramientas de Código**: Lombok, Jakarta Bean Validation
- **Gestor de Dependencias**: Apache Maven

---

## 💻 Instalación y Configuración Local (Quick Start)

### Prerrequisitos
1. **Java JDK 17** o superior instalado.
2. **Apache Maven 3.8+**.
3. **PostgreSQL 15+** en ejecución local o remota.

### Pasos de Configuración

1. **Clonar el repositorio**:
   ```bash
   git clone https://github.com/MiguelGuevara25/wavu-backend.git
   cd wavu-backend
   ```

2. **Configurar la base de datos PostgreSQL**:
   Crea la base de datos `wavu` en PostgreSQL:
   ```sql
   CREATE DATABASE wavu;
   ```

3. **Configurar `application.properties`**:
   Asegúrate de que las credenciales en `src/main/resources/application.properties` coincidan con tu servidor local:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/wavu
   spring.datasource.username=postgres
   spring.datasource.password=tu_contraseña
   ```

4. **Ejecutar las migraciones de Flyway**:
   Flyway se ejecutará automáticamente al iniciar la aplicación, aplicando los scripts `V1__init_schema.sql` y `V2__crear_usuario.sql`.

5. **Compilar y Ejecutar la Aplicación**:
   ```bash
   mvn clean spring-boot:run
   ```

La API estará lista y escuchando en `http://localhost:8080`.

---

## 🧪 Estándares de Código y Manejo de Errores

- **Tratamiento Centralizado de Errores**: Todas las excepciones (`ResourceNotFoundException`, fallos de validación `@Valid`, credenciales inválidas) son capturadas por `@RestControllerAdvice` en `GlobalExceptionHandler` devolviendo respuestas JSON estandarizadas.
- **Formateo de Tiempos**: Manejo unificado de zonas horarias (`America/Lima`) e ISO standard para fechas y horas (`LocalDateTime`, `LocalDate`, `LocalTime`).
- **Inmutabilidad y DTO Pattern**: Separación estricta entre modelos de dominio JPA y DTOs de exposición pública.

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Consulta el archivo `LICENSE` para más detalles.

---
Developed by **Miguel Guevara** — [GitHub](https://github.com/MiguelGuevara25)
