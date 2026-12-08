# NEXOWORK API
## Documento de especificación de requisitos

**Versión:** 1.0  
**Estado:** Borrador inicial  
**Tipo de producto:** API REST empresarial  
**Arquitectura prevista:** Monolito modular  
**Tecnologías principales:** Java 21, Spring Boot, Spring Data JPA y PostgreSQL

---

## 1. Introducción

### 1.1. Propósito

El propósito de NexoWork es proporcionar una API REST que permita a una organización administrar proyectos, colaboradores y tareas desde una plataforma centralizada.

El sistema contará con autenticación, autorización basada en roles, persistencia de información y mecanismos de seguimiento del trabajo.

### 1.2. Problema que se pretende resolver

La administración de proyectos mediante herramientas dispersas puede dificultar la asignación de responsabilidades, el seguimiento de tareas, el control de fechas de entrega y la administración de permisos.

NexoWork busca centralizar estas operaciones y proporcionar una fuente organizada de información sobre proyectos y actividades.

### 1.3. Objetivo general

Desarrollar una API REST segura y mantenible que permita gestionar usuarios, proyectos, colaboradores y tareas de una organización.

### 1.4. Objetivos específicos

- Administrar usuarios y sus roles.
- Autenticar usuarios y controlar sus permisos.
- Crear y administrar proyectos.
- Asignar colaboradores a proyectos.
- Crear, asignar y actualizar tareas.
- Consultar información según el rol y las relaciones del usuario.
- Garantizar la persistencia y consistencia de los datos.

## 2. Alcance del producto

### 2.1. Funcionalidades incluidas en el MVP

1. Autenticación de usuarios.
2. Gestión de usuarios.
3. Administración de proyectos.
4. Asignación de colaboradores.
5. Gestión de tareas.
6. Seguimiento de estados y prioridades.
7. Control de acceso según roles.
8. Consulta y filtrado de información.

### 2.2. Funcionalidades excluidas del MVP

- Chat en tiempo real.
- Notificaciones en tiempo real.
- Aplicación móvil.
- Adjuntos y gestión documental.
- Facturación y pagos.
- Gestión de múltiples organizaciones en una misma instalación.
- Reportes avanzados.
- Arquitectura distribuida de microservicios.

## 3. Actores y roles

El sistema contará con tres roles principales.

### 3.1. ADMIN

Administrador del sistema.

Responsabilidades:

- Registrar usuarios.
- Consultar usuarios.
- Actualizar usuarios.
- Desactivar usuarios.
- Supervisar proyectos y tareas.
- Gestionar operaciones administrativas globales.

### 3.2. PROJECT_MANAGER

Gerente de proyectos.

Responsabilidades:

- Crear proyectos.
- Administrar sus proyectos.
- Incorporar colaboradores.
- Crear tareas.
- Asignar tareas.
- Consultar el progreso de sus proyectos.

### 3.3. MEMBER

Colaborador.

Responsabilidades:

- Consultar los proyectos en los que participa.
- Consultar las tareas que tiene asignadas.
- Actualizar el estado de sus propias tareas.

Se utilizará un único rol global por usuario en el MVP. La participación en proyectos se gestionará independientemente del rol global.

## 4. Requisitos funcionales

| ID | Descripción | Prioridad |
|---|---|---|
| RF-01 | El sistema debe permitir autenticar usuarios mediante correo y contraseña. | Must |
| RF-02 | El administrador debe poder registrar usuarios. | Must |
| RF-03 | El administrador debe poder consultar y actualizar usuarios. | Must |
| RF-04 | El administrador debe poder desactivar usuarios. | Must |
| RF-05 | El sistema debe permitir crear proyectos. | Must |
| RF-06 | El sistema debe permitir modificar y consultar proyectos. | Must |
| RF-07 | El sistema debe permitir agregar y retirar colaboradores de proyectos. | Must |
| RF-08 | El sistema debe permitir crear tareas dentro de proyectos. | Must |
| RF-09 | El sistema debe permitir asignar tareas a colaboradores. | Must |
| RF-10 | El sistema debe permitir actualizar estados y prioridades de tareas. | Must |
| RF-11 | El sistema debe permitir consultar y filtrar tareas. | Must |
| RF-12 | El sistema debe restringir operaciones de acuerdo con roles y permisos. | Must |

## 5. Requisitos no funcionales

| ID | Descripción |
|---|---|
| RNF-01 | Las contraseñas deberán almacenarse mediante hash seguro y nunca en texto plano. |
| RNF-02 | Las operaciones protegidas deberán requerir autenticación. |
| RNF-03 | Los usuarios no podrán acceder a recursos fuera de sus permisos. |
| RNF-04 | Las credenciales deberán configurarse mediante variables de entorno. |
| RNF-05 | El código deberá organizarse mediante módulos y responsabilidades separadas. |
| RNF-06 | La información deberá conservarse después del reinicio del contenedor PostgreSQL. |
| RNF-07 | La API utilizará HTTP y JSON. |
| RNF-08 | Los errores deberán tener una estructura de respuesta consistente. |
| RNF-09 | Las reglas de negocio críticas deberán disponer de pruebas automatizadas. |
| RNF-10 | Los endpoints deberán documentarse mediante OpenAPI. |
| RNF-11 | Las operaciones CRUD habituales tendrán como objetivo un tiempo de respuesta inferior a 500 ms en un entorno de prueba definido. |
| RNF-12 | Los registros del sistema no deberán exponer contraseñas ni tokens. |

## 6. Reglas de negocio

| ID | Regla |
|---|---|
| RN-01 | Cada usuario debe tener un correo electrónico único. |
| RN-02 | Los usuarios inactivos no podrán iniciar sesión. |
| RN-03 | Los usuarios inactivos no podrán recibir nuevas asignaciones. |
| RN-04 | Cada proyecto tendrá un gerente responsable. |
| RN-05 | Un proyecto podrá tener varios colaboradores. |
| RN-06 | Cada tarea pertenecerá a un proyecto. |
| RN-07 | Una tarea solo podrá asignarse a un colaborador activo del proyecto correspondiente. |
| RN-08 | Un colaborador solo podrá modificar el estado de sus propias tareas. |
| RN-09 | Un gerente solo podrá administrar los proyectos que tiene a su cargo. |
| RN-10 | El administrador tendrá acceso a las operaciones administrativas globales. |
| RN-11 | Los usuarios y proyectos con historial no se eliminarán físicamente; se desactivarán o cancelarán. |
| RN-12 | La fecha de vencimiento de una tarea no podrá superar la fecha de finalización del proyecto, cuando esta esté definida. |

## 7. Historias de usuario y criterios de aceptación

### HU-01. Inicio de sesión

**Como** usuario registrado,  
**quiero** iniciar sesión mediante correo y contraseña,  
**para** acceder a las funcionalidades autorizadas para mi rol.

Criterios de aceptación:

- CA-01: Las credenciales válidas de un usuario activo permiten autenticarse.
- CA-02: Las credenciales incorrectas producen un rechazo de autenticación.
- CA-03: Los usuarios inactivos no pueden iniciar sesión.
- CA-04: Las respuestas no exponen contraseñas.

### HU-02. Administración de usuarios

**Como** administrador,  
**quiero** registrar y gestionar usuarios,  
**para** controlar quién puede utilizar el sistema.

Criterios de aceptación:

- CA-01: Solo el administrador autenticado puede registrar usuarios.
- CA-02: Se validan los campos obligatorios.
- CA-03: No se permiten correos duplicados.
- CA-04: Las contraseñas se almacenan mediante hash seguro.
- CA-05: El administrador puede consultar, actualizar y desactivar usuarios.

### HU-03. Creación de proyectos

**Como** gerente de proyectos,  
**quiero** crear proyectos,  
**para** organizar el trabajo de la organización.

Criterios de aceptación:

- CA-01: El gerente debe estar autenticado.
- CA-02: El nombre del proyecto es obligatorio.
- CA-03: Debe existir un responsable.
- CA-04: El proyecto debe comenzar en un estado permitido.
- CA-05: Un colaborador sin permisos no puede crear proyectos.

### HU-04. Asignación de colaboradores

**Como** gerente de proyectos,  
**quiero** agregar colaboradores a mis proyectos,  
**para** distribuir responsabilidades.

Criterios de aceptación:

- CA-01: Solo el gerente responsable o un administrador puede realizar asignaciones.
- CA-02: El colaborador debe existir y estar activo.
- CA-03: No se permiten asignaciones duplicadas.
- CA-04: Los colaboradores agregados pueden consultar el proyecto.

### HU-05. Creación y asignación de tareas

**Como** gerente de proyectos,  
**quiero** crear tareas y asignarlas a colaboradores,  
**para** distribuir el trabajo.

Criterios de aceptación:

- CA-01: La tarea debe pertenecer a un proyecto existente.
- CA-02: El título es obligatorio.
- CA-03: La prioridad debe ser válida.
- CA-04: El usuario asignado debe ser colaborador activo del proyecto.
- CA-05: La fecha de vencimiento debe respetar la fecha de finalización del proyecto, cuando esté definida.

### HU-06. Actualización de tareas

**Como** colaborador,  
**quiero** actualizar el estado de mis tareas,  
**para** reflejar mi progreso.

Criterios de aceptación:

- CA-01: Puede modificar el estado de sus propias tareas.
- CA-02: No puede modificar las tareas de otros colaboradores.
- CA-03: Solo se aceptan los estados definidos.
- CA-04: Los cambios se conservan en PostgreSQL.

### HU-07. Consulta de tareas

**Como** colaborador,  
**quiero** consultar mis tareas,  
**para** conocer mis responsabilidades y fechas de entrega.

Criterios de aceptación:

- CA-01: Solo recibe las tareas que tiene asignadas.
- CA-02: Puede filtrar por estado y prioridad.
- CA-03: No puede consultar tareas fuera de sus permisos.

## 8. Estados y prioridades

### 8.1. Estados de proyectos

- `PLANNED`: planificado.
- `ACTIVE`: en ejecución.
- `COMPLETED`: finalizado.
- `CANCELLED`: cancelado.

### 8.2. Estados de tareas

- `TODO`: pendiente.
- `IN_PROGRESS`: en desarrollo.
- `BLOCKED`: bloqueada.
- `DONE`: completada.

### 8.3. Prioridades

- `LOW`: baja.
- `MEDIUM`: media.
- `HIGH`: alta.

Los cambios permitidos entre estados se especificarán durante el diseño e implementación de las reglas de dominio.

## 9. Supuestos y decisiones iniciales

1. El MVP representa una organización por instalación.
2. No habrá registro público de usuarios.
3. El primer administrador se provisionará mediante un procedimiento controlado.
4. Los usuarios tendrán un único rol global.
5. Un gerente podrá participar como colaborador en proyectos.
6. Las tareas pertenecerán a un único proyecto.
7. Un proyecto podrá tener varios colaboradores.
8. La API será el principal producto de esta primera etapa.

## 10. Definición de terminado

Una funcionalidad se considerará terminada cuando:

1. Cumpla sus requisitos y criterios de aceptación.
2. Respete las reglas de negocio.
3. Incluya las validaciones necesarias.
4. Respete los permisos de acceso.
5. Disponga de pruebas automatizadas apropiadas.
6. Gestione errores de forma consistente.
7. Tenga documentación actualizada.
8. Haya pasado la revisión de código.
9. Supere la compilación y las pruebas del proyecto.

## 11. Fuera del alcance

No se implementarán en el MVP:

- Chat.
- Notificaciones en tiempo real.
- Aplicación Android.
- Adjuntos.
- Pagos.
- Facturación.
- Multiempresa.
- Reportes avanzados.
- Microservicios distribuidos.

## 12. Control de cambios

| Versión | Descripción |
|---|---|
| 1.0 | Primera propuesta de requisitos y alcance del MVP. |

Los cambios posteriores deberán documentarse para mantener trazabilidad entre requisitos, historias de usuario, implementación y pruebas.
