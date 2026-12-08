# ToDoApp - Aplicación Móvil Android para Gestión de Tareas

**ToDoApp** es una aplicación nativa para Android desarrollada en **Kotlin** como Proyecto Final de la asignatura *Desarrollo de Aplicaciones Móviles* (Carrera de Desarrollo de Software Multiplataforma).

La aplicación administra usuarios y listas de tareas consumiendo una **API REST de backend (Node.js + Express + Prisma + SQLite)** mediante el cliente HTTP **Retrofit 2** y corrutinas de Kotlin, manteniendo además una base de datos local **Room** como caché y persistencia local.

> **Nota sobre la dirección IP del servidor:** La dirección IP configurada por defecto es `http://192.168.1.101:3000/`. La IP depende de la red Wi-Fi local a la que esté conectada la computadora que ejecuta el servidor; si cambia de red, únicamente se actualiza la constante `BASE_URL` dentro del archivo `RetrofitClient.kt`.

---

## 📋 Características Principales

- **Gestión Completa de Tareas (CRUD):** Crear, consultar, filtrar, ordenar, editar, cambiar estados (*Pendiente, En progreso, Completada*) y eliminar tareas.
- **Cliente HTTP con Retrofit 2:** Integración con la API REST del servidor (`POST /users`, `GET /users`, `GET /users/:id/tasks`, `POST /tasks`, `PATCH /tasks/:id`, `DELETE /tasks/:id`).
- **Persistencia Local con Room DB:** Base de datos SQLite local (`AppDatabase`) para almacenar usuarios y tareas mediante claves primarias UUID `String`.
- **Preferencias con DataStore:** Guardado asíncrono en DataStore Preferences del UUID del usuario activo (`userId`), notificaciones locales, temas visuales y selector de idioma.
- **Seguridad y Biometría (Sensor 1):** Autenticación por **Huella Digital / Biometría (`BiometricPrompt`)** obligatoria para crear, ver, editar o eliminar tareas con prioridad **Crítica**.
- **Sensor de Movimiento / Acelerómetro (Sensor 2):** Detección de movimiento brusco al agitar el celular (`ShakeDetector`, `Sensor.TYPE_ACCELEROMETER`) para desplegar un diálogo de confirmación que permite completar tareas pendientes.
- **Personalización de Temas:**
  - Modo Oscuro Clásico
  - Modo Claro Pergamino
  - Tema Especial Doom (Avengers Doomsday Navideño - Verde Esmeralda)
- **Soporte Multiidioma en Tiempo Real:** Cambio dinámico entre **Español** e **Inglés** (`AppCompatDelegate.setApplicationLocales`).
- **Resiliencia y Manejo de Errores HTTP:** Intercepción y manejo estricto de códigos HTTP (`200 OK`, `201 Created`, `204 No Content`, `400 Bad Request`, `404 Not Found`, `409 Conflict`, `500 Server Error`).

---

## 🔒 Autenticación y Comportamiento Offline/Red

### Inicio de Sesión Local:
- Dado que el servidor Node.js/Prisma por razones de privacidad **nunca devuelve las contraseñas ni sus hashes** en el endpoint `GET /users`, el inicio de sesión se valida localmente contra la base de datos **Room**, comparando la contraseña ingresada con el hash SHA-256 y salt almacenado durante el registro.

### Tráfico Cleartext (`android:usesCleartextTraffic="true"`):
- Se incluye la propiedad `android:usesCleartextTraffic="true"` en `AndroidManifest.xml` debido a que el servidor de pruebas en la red Wi-Fi local funciona bajo el protocolo HTTP no cifrado (`http://192.168.1.101:3000/`) en lugar de HTTPS.

### Comportamiento ante Falta de Conexión:
- **Consulta de Tareas (Lectura):** Si el servidor no responde o no hay internet (`IOException`), la aplicación consulta las tareas previamente guardadas en la base de datos local Room para que el usuario pueda seguir viendo su información.
- **Registro, Creación, Edición y Eliminación:** El registro de usuarios (`POST /users`), creación de tareas (`POST /tasks`), actualización (`PATCH /tasks/:id`) y eliminación (`DELETE /tasks/:id`) **requieren obligatoriamente la confirmación exitosa del servidor** (HTTP 200, 201 o 204). Si el servidor responde con error (400, 404, 409, 500) o no hay conexión, la app muestra un Toast con el mensaje/código de error y cancela la modificación local en Room.

---

## 🛠️ Requisitos del Sistema e Instalación

### Requisitos Prerequisito:
- **Android Studio:** 2026.1 o posterior.
- **SDK de Android:** `compileSdk 37`, `minSdk 24` (Android 7.0+).
- **Servidor Backend API REST:** Node.js 22.18+ ejecutando el servidor de prueba Prisma en el puerto `3000`.

### Pasos de Instalación:
1. Abrir el proyecto en Android Studio.
2. Si la IP del servidor cambia, actualizar la constante en `RetrofitClient.kt`:
   ```kotlin
   const val BASE_URL = "http://192.168.1.101:3000/"
   ```
3. Sincronizar el proyecto con Gradle (`Gradle Sync`).
4. Conectar un dispositivo móvil por USB (o iniciar un Emulador de Android) y presionar **Run (▶️)** o ejecutar `./gradlew assembleDebug`.

---

## 📐 Arquitectura y Estructura del Proyecto

El proyecto sigue una arquitectura por capas desacopladas (UI, Lógica de Negocio y Datos):

```text
com.example.todoapp
│
├── api/                   # Capa de Red HTTP (Retrofit)
│   ├── ApiService.kt      # Interfaz con endpoints POST /users, GET /users/:id/tasks, POST, PATCH, DELETE /tasks
│   └── RetrofitClient.kt  # Singleton Retrofit con BASE_URL, OkHttp LoggingInterceptor y Gson
│
├── data/                  # Capa de Persistencia Local (Room DB)
│   ├── model/             # DTOs de comunicación REST (Usuario, Tarea, RegistroRequest, TareaRequest)
│   ├── AppDatabase.kt     # Base de Datos Room (Versión 2 con fallbackToDestructiveMigration)
│   ├── UserEntity.kt      # Entidad de Usuario (UUID String Primary Key)
│   ├── UserDao.kt         # Consultas SQL para Usuarios
│   ├── TareaEntity.kt     # Entidad de Tarea (UUID String Primary Key)
│   └── TareaDao.kt        # Consultas SQL para Tareas
│
├── logic/                 # Capa de Lógica de Negocio y Repositorios
│   ├── UserRepository.kt  # Registro remoto HTTP y autenticación local Room
│   ├── TareaRepository.kt # CRUD de tareas con sincronización API REST y Room
│   ├── SessionManager.kt  # Almacenamiento asíncrono con DataStore Preferences
│   ├── ShakeDetector.kt   # Sensor 1: Acelerómetro (Sensor.TYPE_ACCELEROMETER)
│   ├── BiometricAuthHelper.kt # Sensor 2: Biometría por Huella Digital (BiometricPrompt)
│   ├── NotificacionesHelper.kt # Canal y alertas de Notificaciones Locales
│   ├── Validador.kt       # Validaciones de formularios (correo, contraseña >= 8 car)
│   ├── Etiquetas.kt       # Mapeo de traducciones e idiomas
│   └── Extensiones.kt     # Estilizado dinámico de temas y navegación
│
└── Activities (UI)        # Capa de Presentación
    ├── MainActivity.kt    # Pantalla de Login
    ├── MainActivity2.kt   # Pantalla de Registro
    ├── MainActivity3.kt   # Pantalla Principal de Lista de Tareas
    ├── MainActivity4.kt   # Formulario de Crear / Editar Tarea
    └── MainActivity5.kt   # Pantalla de Configuraciones y Ajustes
```

---

## 🌐 API REST Utilizada y Respuestas HTTP

### Endpoints Consumidos:
| Método | Ruta HTTP | Descripción |
| :--- | :--- | :--- |
| `POST` | `/users` | Registrar nuevo usuario (`name`, `email`, `password`, `photoUrl`). |
| `GET` | `/users` | Consultar la lista de usuarios registrados. |
| `GET` | `/users/:id/tasks` | Listar todas las tareas asignadas a un usuario especifico por su UUID. |
| `POST` | `/tasks` | Crear una nueva tarea enviando `title`, `description`, `userId`, `completed`. |
| `PATCH` | `/tasks/:id` | Actualización parcial de una tarea existente. |
| `DELETE` | `/tasks/:id` | Eliminar una tarea por su UUID (devuelve HTTP 204 No Content). |

### Manejo de Códigos de Estado HTTP:
- **`200 OK` / `201 Created` / `204 No Content`:** Operación exitosa en el servidor.
- **`409 Conflict`:** Muestra *"Ese correo ya está registrado (HTTP 409)"*.
- **`400 Bad Request`:** Muestra *"Datos inválidos (HTTP 400)"*.
- **`404 Not Found`:** Muestra *"Recurso no encontrado (HTTP 404)"*.
- **`500 Internal Server Error`:** Muestra *"Error en el servidor (HTTP 500)"*.
- **`IOException` (Sin Internet / Servidor Apagado):** Notifica al usuario de la falla de conexión.
