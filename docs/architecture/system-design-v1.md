# NEXOWORK API
# Documento de diseño del sistema

**Versión:** 1.0  
**Estado:** Borrador de diseño  
**Arquitectura:** Monolito modular por funcionalidades  
**Tecnologías:** Java 21, Spring Boot, Spring Data JPA, Hibernate y PostgreSQL.

## 1. Objetivo del diseño

Definir la arquitectura lógica, la organización interna, las entidades del dominio, las relaciones entre ellas y los contratos iniciales de la API REST de NexoWork.

El diseño se fundamenta en el documento `requirements-v1.md`.

## 2. Decisión arquitectónica

Se utilizará una arquitectura de monolito modular con separación por capas y organización por funcionalidades.

La aplicación será un único artefacto ejecutable, pero sus funcionalidades estarán organizadas en módulos independientes a nivel lógico.

Los módulos principales serán:

- Authentication.
- Users.
- Projects.
- Tasks.

Se descarta inicialmente una arquitectura distribuida de microservicios porque el alcance del MVP no justifica su complejidad operativa.

## 3. Arquitectura por capas

El flujo general será:

Cliente HTTP → Security → Controller → Service → Repository → JPA/Hibernate → JDBC → PostgreSQL.

### 3.1. Controller

Responsable de recibir solicitudes HTTP, validar los datos de entrada y devolver respuestas.

### 3.2. Service

Responsable de ejecutar las reglas de negocio, validar operaciones y coordinar transacciones.

### 3.3. Repository

Responsable de las operaciones de persistencia mediante Spring Data JPA.

### 3.4. Entity

Representa los objetos persistentes del dominio.

### 3.5. DTO

Representa los objetos utilizados para transportar datos entre la API y sus clientes.

### 3.6. Mapper

Se encarga de transformar entidades y DTOs.

### 3.7. Security

Gestionará autenticación y autorización mediante Spring Security y JWT.

### 3.8. Common

Contendrá componentes compartidos, como el manejo centralizado de excepciones.

## 4. Organización de paquetes

```text
com.dubantech.nexowork/
├── NexoWorkApiApplication.java
├── common/
│   └── exception/
├── config/
├── security/
├── auth/
│   ├── controller/
│   ├── dto/
│   └── service/
├── users/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── mapper/
│   ├── repository/
│   └── service/
├── projects/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── mapper/
│   ├── repository/
│   └── service/
└── tasks/
    ├── controller/
    ├── dto/
    ├── entity/
    ├── mapper/
    ├── repository/
    └── service/
```

## 5. Modelo de dominio

Las entidades principales serán:

- User.
- Project.
- ProjectMember.
- Task.

### 5.1. User

Atributos:

- id: Long.
- firstName: String.
- lastName: String.
- email: String.
- passwordHash: String.
- role: UserRole.
- active: Boolean.
- createdAt: Instant.
- updatedAt: Instant.

El correo será único y se normalizará a minúsculas antes de almacenarse.

Los roles serán:

- ADMIN.
- PROJECT_MANAGER.
- MEMBER.

### 5.2. Project

Atributos:

- id: Long.
- name: String.
- description: String.
- status: ProjectStatus.
- managerId: Long.
- startDate: LocalDate.
- endDate: LocalDate.
- createdAt: Instant.
- updatedAt: Instant.

Cada proyecto tendrá un gerente responsable.

### 5.3. ProjectMember

Entidad asociativa entre usuarios y proyectos.

Atributos:

- id: Long.
- projectId: Long.
- userId: Long.
- membershipStatus: MembershipStatus.
- joinedAt: Instant.

Se establecerá una restricción UNIQUE sobre `(project_id, user_id)`.

Estados:

- ACTIVE.
- REMOVED.

Esta entidad permitirá representar la relación muchos a muchos entre usuarios y proyectos, conservando información de participación.

### 5.4. Task

Atributos:

- id: Long.
- title: String.
- description: String.
- status: TaskStatus.
- priority: TaskPriority.
- projectId: Long.
- assigneeId: Long, nullable.
- createdById: Long.
- dueDate: LocalDate.
- createdAt: Instant.
- updatedAt: Instant.

Una tarea pertenecerá a un proyecto, podrá estar inicialmente sin asignar y conservará la referencia al usuario que la creó.

## 6. Relaciones del modelo

- User 1:N Project, mediante la responsabilidad de gerencia.
- User 1:N ProjectMember.
- Project 1:N ProjectMember.
- Project 1:N Task.
- User 1:N Task, como responsable asignado.
- User 1:N Task, como creador.

La relación muchos a muchos entre User y Project estará resuelta mediante ProjectMember.

## 7. Enumeraciones del dominio

### UserRole

```java
ADMIN,
PROJECT_MANAGER,
MEMBER
```

### ProjectStatus

```java
PLANNED,
ACTIVE,
COMPLETED,
CANCELLED
```

### TaskStatus

```java
TODO,
IN_PROGRESS,
BLOCKED,
DONE
```

### TaskPriority

```java
LOW,
MEDIUM,
HIGH
```

### MembershipStatus

```java
ACTIVE,
REMOVED
```

## 8. Reglas de integridad y dominio

1. Los correos electrónicos deben ser únicos.
2. Las contraseñas nunca se almacenarán en texto plano.
3. Los usuarios inactivos no podrán autenticarse.
4. Cada proyecto tendrá un gerente responsable.
5. Cada tarea pertenecerá a un proyecto.
6. Los usuarios solo podrán recibir tareas de proyectos en los que estén activos como colaboradores.
7. Los colaboradores no podrán modificar tareas de otros usuarios.
8. Los gerentes solo podrán administrar sus proyectos.
9. Los datos históricos deberán conservarse.
10. Las operaciones que afecten múltiples registros deberán utilizar transacciones cuando corresponda.

## 9. Diseño inicial de la base de datos

Tablas previstas:

- app_users.
- projects.
- project_members.
- tasks.

Se utilizarán:

- Claves primarias BIGINT con generación de identidad.
- Claves foráneas para establecer relaciones.
- Restricciones UNIQUE para evitar duplicados.
- Restricciones NOT NULL para campos obligatorios.
- Restricciones CHECK para condiciones de integridad.
- Índices para consultas frecuentes.

La estructura física se gestionará posteriormente mediante migraciones Flyway.

Hibernate utilizará `ddl-auto: validate`.

## 10. Diseño inicial de la API REST

La API utilizará el prefijo `/api/v1`.

### Authentication

- POST /api/v1/auth/login
- GET /api/v1/auth/me

### Users

- POST /api/v1/users
- GET /api/v1/users
- GET /api/v1/users/{id}
- PATCH /api/v1/users/{id}
- PATCH /api/v1/users/{id}/status

### Projects

- POST /api/v1/projects
- GET /api/v1/projects
- GET /api/v1/projects/{id}
- PATCH /api/v1/projects/{id}
- POST /api/v1/projects/{id}/members
- GET /api/v1/projects/{id}/members
- DELETE /api/v1/projects/{id}/members/{userId}

### Tasks

- POST /api/v1/projects/{id}/tasks
- GET /api/v1/projects/{id}/tasks
- GET /api/v1/tasks/mine
- GET /api/v1/tasks/{id}
- PATCH /api/v1/tasks/{id}
- PATCH /api/v1/tasks/{id}/status
- PATCH /api/v1/tasks/{id}/assignee

## 11. Seguridad

Se utilizará Spring Security para autenticación y autorización.

El mecanismo previsto será JWT para las solicitudes a la API.

Las contraseñas se protegerán mediante BCrypt.

La autorización verificará tanto el rol global del usuario como su relación con el recurso solicitado.

No se expondrán credenciales ni información sensible en las respuestas.

## 12. Decisiones arquitectónicas

| ID | Decisión |
|---|---|
| ADR-001 | Monolito modular |
| ADR-002 | Organización por funcionalidades |
| ADR-003 | PostgreSQL como base de datos |
| ADR-004 | Spring Data JPA con Hibernate |
| ADR-005 | DTOs para transferencia de datos |
| ADR-006 | Spring Security y JWT |
| ADR-007 | Flyway para migraciones |

## 13. Aspectos pendientes de validación

- Transiciones permitidas entre estados de tareas y proyectos.
- Condiciones para retirar colaboradores con tareas pendientes.
- Política de actualización de proyectos.
- Restricciones de fechas.
- Política de sesiones y expiración de JWT.
- Índices definitivos según los patrones de consulta.

## 14. Control de versiones del diseño

| Versión | Descripción |
|---|---|
| 1.0 | Primera propuesta de arquitectura, modelo de dominio y contratos iniciales de API.
