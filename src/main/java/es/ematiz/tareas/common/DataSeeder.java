package es.ematiz.tareas.common;

import es.ematiz.tareas.task.TaskDtos.CreateTaskRequest;
import es.ematiz.tareas.task.TaskService;
import es.ematiz.tareas.user.UserDtos.CreateUserRequest;
import es.ematiz.tareas.user.UserDtos.UserResponse;
import es.ematiz.tareas.user.UserRepository;
import es.ematiz.tareas.user.UserService;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Carga 3 usuarios y 14 tareas de ejemplo al arrancar, si la base de datos está vacía. */
@Component
@ConditionalOnProperty(name = "app.seed", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    /** título, descripción, estado, prioridad, días hasta la fecha límite (o null), índice de usuario (o null) */
    private record SampleTask(
            String title, String description, String status, String priority, Integer days, Integer user) {}

    private static final List<SampleTask> TASKS = List.of(
            new SampleTask("Preparar la demo del sprint", "Revisar el guion con el equipo.", "pendiente", "alta", 2, 0),
            new SampleTask("Revisar el pull request del login", "", "en_curso", "media", 1, 1),
            new SampleTask("Actualizar dependencias", "Spring Boot y H2.", "pendiente", "baja", 10, 2),
            new SampleTask("Documentar la API de usuarios", "", "completada", "media", -3, 0),
            new SampleTask("Corregir el estilo del botón de borrar", "", "pendiente", "baja", null, 1),
            new SampleTask("Escribir tests del módulo de usuarios", "", "completada", "alta", -5, 2),
            new SampleTask("Migrar la base de datos de pruebas", "Copia antes de migrar.", "en_curso", "alta", -1, 0),
            new SampleTask("Llamar al cliente por la factura", "", "pendiente", "media", -2, null),
            new SampleTask("Configurar el entorno de staging", "", "pendiente", "media", 7, 1),
            new SampleTask("Revisar los logs de errores", "", "completada", "baja", null, 2),
            new SampleTask("Preparar la reunión de planificación", "", "pendiente", "media", 3, 0),
            new SampleTask("Añadir paginación al listado", "", "completada", "media", -10, 1),
            new SampleTask("Investigar el error 500 al crear usuarios", "", "en_curso", "alta", 0, 2),
            new SampleTask("Limpiar ramas antiguas del repositorio", "", "pendiente", "baja", 14, null));

    private final UserRepository userRepository;
    private final UserService users;
    private final TaskService tasks;

    public DataSeeder(UserRepository userRepository, UserService users, TaskService tasks) {
        this.userRepository = userRepository;
        this.users = users;
        this.tasks = tasks;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        List<UserResponse> created = List.of(
                users.create(new CreateUserRequest("Ana García", "ana@example.com")),
                users.create(new CreateUserRequest("Luis Martín", "luis@example.com")),
                users.create(new CreateUserRequest("Marta Ruiz", "marta@example.com")));
        LocalDate today = LocalDate.now();
        for (SampleTask t : TASKS) {
            tasks.create(new CreateTaskRequest(
                    t.title(),
                    t.description(),
                    t.status(),
                    t.priority(),
                    t.days() != null ? today.plusDays(t.days()) : null,
                    t.user() != null ? created.get(t.user()).id() : null));
        }
        log.info("Datos de ejemplo cargados: {} usuarios y {} tareas", created.size(), TASKS.size());
    }
}
