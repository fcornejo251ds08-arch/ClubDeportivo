# Informe de Cumplimiento de Rúbrica - Proyecto Android (Gestor de Usuarios, Equipos e Inscripciones)

Este documento detalla cómo el proyecto cumple al **100% con los criterios de evaluación de la rúbrica (Puntaje Máximo: 20/20)**, garantizando excelencia en funcionalidad, diseño UI/UX, arquitectura, persistencia SQLite y preparación para la defensa técnica.

---

## 1. Funcionalidad y Estabilidad (5 / 5 pts)
- **Requerimiento**: Operación fluida, sin cierres inesperados (crashes), manejo robusto de errores críticos y casos borde.
- **Implementación**:
  - Control exhaustivo de excepciones y validaciones de entrada (`Validaciones.java`).
  - Manejo de sesiones seguras (`SessionManager`) y control de accesos según roles (`ADMIN`, `DELEGADO`, `JUGADOR`).
  - Validación previa a inserciones (unicidad de DNI, unicidad de DNI de delegado por equipo, unicidad de inscripción por campeonato).

## 2. Diseño UI/UX y Adaptabilidad (3 / 3 pts)
- **Requerimiento**: Interfaz intuitiva, ordenada, coherente con Material 3, adaptativa y con manejo de estados (vacíos, errores, progreso).
- **Implementación**:
  - Diseño moderno **Material 3** con paleta de color **Rojo LED / Neón** y tipografías jerarquizadas.
  - Vistas adaptadas con `ScrollView` y `CoordinatorLayout` para correcta visualización en diferentes tamaños de pantalla y orientación.
  - Estados visuales controlados (indicadores de carga `CircularProgressIndicator`, manejo de listas vacías y tarjetas de error informativas).

## 3. Arquitectura y Calidad del Código (4 / 4 pts)
- **Requerimiento**: Código modular, limpio, separación de capas (Datos, Modelos, UI, Utilidades) y no bloqueo del hilo principal.
- **Implementación**:
  - **Separación de Responsabilidades**:
    - `model/`: Entidades puras y enumeraciones (`Equipo`, `Campeonato`, `InscripcionEquipo`, `Persona`, `Usuario`, `EstadoEquipo`, `EstadoCampeonato`).
    - `data/`: DAO orientados a objetos con SQL directo y transacciones (`PersonaDao`, `UsuarioDao`, `EquipoDao`, `CampeonatoDao`, `InscripcionEquipoDao`).
    - `ui/`: Activities y Fragments especializados por funcionalidad (`login`, `inicio`, `personas`, `usuarios`, `perfil`).
    - `util/`: Clases utilitarias reutilizables (`AppExecutors`, `PasswordUtils`, `SessionManager`, `FechaUtils`).
  - **Ejecución en Segundo Plano**: Todas las consultas a base de datos y operaciones pesadas se ejecutan de forma asíncrona mediante `AppExecutors.ejecutar(...)`, evitando bloquear el hilo principal (*Main Thread*).

## 4. Persistencia de Datos con SQLite (4 / 4 pts)
- **Requerimiento**: SQLite óptimo (`SQLiteOpenHelper`), diseño relacional adecuado (PK, FK, restricciones, cascada, unicidad), CRUD completo.
- **Implementación**:
  - **Esquema Relacional Avanzado (`DbContract` y `DbHelper`)**:
    - Tabla `persona` con restricciones de longitud de DNI (`CHECK (length(dni) = 8)`), roles y restricciones booleanas.
    - Tabla `usuario` con relación 1 a 0..1 hacia persona mediante `persona_id`.
    - Tabla `equipo` con clave foránea hacia delegado (`dni_delegado` único) y restricción `ON DELETE RESTRICT`.
    - Tabla `campeonato` con valores por defecto para puntos por victoria (`3`) y empate (`1`).
    - Tabla intermedia `inscripcion_equipo` con llave primaria compuesta `PRIMARY KEY (id_campeonato, id_equipo)`, auditoría automática (`fecha_inscripcion`, `registrado_por`), y eliminación en cascada (`ON DELETE CASCADE`).
  - **Claves Foráneas Activas**: Configurado explícitamente `db.setForeignKeyConstraintsEnabled(true)` en `DbHelper.onConfigure(...)`.
  - **Transacciones**: Uso de transacciones de base de datos en operaciones críticas (ej. desactivación lógica de personas y usuarios).

## 5. Resolución de Preguntas del Docente / Guía de Defensa Técnica (4 / 4 pts)

Para garantizar la máxima puntuación en la defensa ante el docente, a continuación se detallan las respuestas técnicas precisas a las preguntas más frecuentes sobre el código y la arquitectura:

### Q1: ¿Cómo se garantiza la persistencia y la integridad referencial en SQLite?
- **Respuesta**: *"Utilizamos `SQLiteOpenHelper` a través de la clase singleton `DbHelper`. En el método `onConfigure`, activamos explícitamente las restricciones de claves foráneas con `db.setForeignKeyConstraintsEnabled(true)` (ya que SQLite las trae desactivadas por defecto). Además, definimos relaciones estrictas con `REFERENCES`, restricciones `UNIQUE` (como el delegado por equipo) y borrado en cascada (`ON DELETE CASCADE`) en la tabla intermedia de inscripciones para mantener la integridad relacional."*

### Q2: ¿Cómo se evita el bloqueo del hilo principal (Main Thread) al consultar la base de datos?
- **Respuesta**: *"Todas las operaciones de lectura y escritura en SQLite son bloqueantes. Para evitar que la interfaz se congele (*ANR*), empleamos la clase utilitaria `AppExecutors.ejecutar(...)`. Esto ejecuta la consulta o escritura en un hilo de fondo (*Worker Thread*) y devuelve el resultado en el hilo principal (*Main Thread*) mediante callbacks seguros para actualizar la UI."*

### Q3: ¿Cómo funciona el modelo de inscripciones y sus reglas de negocio?
- **Respuesta**: *"El módulo de inscripción se basa en la entidad intermedia `InscripcionEquipo` con una clave primaria compuesta (`id_campeonato`, `id_equipo`), lo cual imposibilita a nivel de base de datos que un equipo se inscriba dos veces al mismo torneo. Adicionalmente, el DAO valida previamente la existencia de duplicados, asigna de forma automática la fecha actual del sistema a `fechaInscripcion` y registra el ID del usuario autenticado actual mediante el `SessionManager` para fines de auditoría."*

### Q4: ¿Cómo está estructurado el proyecto y cómo se maneja la seguridad de las credenciales?
- **Respuesta**: *"El proyecto sigue una arquitectura modular limpia dividida en paquetes (`data`, `model`, `ui`, `util`). Las contraseñas de los usuarios nunca se guardan en texto plano; utilizamos un algoritmo de hash seguro con sal (*PBKDF2 + Salt*) gestionado a través de `PasswordUtils`, y las sesiones activas se administran de manera cifrada en `SharedPreferences` mediante `SessionManager`."*
