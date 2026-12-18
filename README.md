# Gestor de tareas

API REST de gestión de tareas con un frontend web sencillo. Es el proyecto que usamos a lo largo del curso de Claude Code: cada alumno lo clona en la primera práctica y trabaja sobre él en todos los módulos.

Java 21, Spring Boot 4.2, Spring Data JPA y H2. El frontend es HTML, CSS y JavaScript sin compilación.

## Requisitos

- JDK 21 (el wrapper de Maven descarga Maven, no hace falta instalarlo)
- Git

## Puesta en marcha

```bash
git clone <URL-del-repositorio>
cd gestor-tareas
cp .env.example .env             # En Windows: copy .env.example .env
./mvnw spring-boot:run           # En Windows: .\mvnw.cmd spring-boot:run
```

La primera vez que arranca con la base de datos vacía carga datos de ejemplo: 3 usuarios y 14 tareas. Con la aplicación en marcha, el frontend está en http://localhost:8080.

Para volver a los datos de ejemplo, para la aplicación, borra la carpeta `data/` y arráncala de nuevo.

Si `./mvnw` da «Permission denied», ejecuta antes `chmod +x mvnw`.

## Tests y formato

```bash
./mvnw test                # tests con JUnit
./mvnw spotless:apply      # formatea el código
./mvnw spotless:check      # comprueba el formato sin cambiar nada
```

## API

| Método | Ruta | Descripción |
| --- | --- | --- |
| GET | /api/health | Estado del servicio |
| GET | /api/users | Lista de usuarios |
| POST | /api/users | Crea un usuario |
| GET | /api/users/{id} | Detalle de un usuario |
| GET | /api/tasks | Lista paginada de tareas (`page`, `size`, `userId`) |
| POST | /api/tasks | Crea una tarea |
| GET | /api/tasks/{id} | Detalle de una tarea |
| PATCH | /api/tasks/{id} | Modifica una tarea |
| DELETE | /api/tasks/{id} | Borra una tarea |

Cada tarea tiene título, descripción, estado (`pendiente`, `en_curso`, `completada`), prioridad (`baja`, `media`, `alta`), fecha límite opcional y usuario asignado opcional. Los errores se devuelven como `{"status": 400, "message": "..."}`.

Prueba rápida:

```bash
curl -s localhost:8080/api/tasks?size=3
curl -s -X POST localhost:8080/api/tasks -H 'content-type: application/json' -d '{"title":"Mi primera tarea"}'
```

En Windows (PowerShell), usa `Invoke-RestMethod` en lugar de `curl`.

## Estructura

```
src/main/java/es/ematiz/tareas/
  GestorTareasApplication.java   punto de entrada
  common/                        salud, errores y datos de ejemplo
  user/                          usuarios: entidad, repositorio, servicio y controlador
  task/                          tareas: entidad, repositorio, servicio y controlador
src/main/resources/
  application.properties         configuración (lee también .env)
  static/                        frontend
src/test/java/                   tests con JUnit y MockMvc
```

## Licencia

MIT. Ver [LICENSE](LICENSE).
