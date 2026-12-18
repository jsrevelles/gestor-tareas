package es.ematiz.tareas.task;

import es.ematiz.tareas.common.ApiExceptions.InvalidInput;
import es.ematiz.tareas.common.ApiExceptions.NotFound;
import es.ematiz.tareas.task.TaskDtos.CreateTaskRequest;
import es.ematiz.tareas.task.TaskDtos.TaskPage;
import es.ematiz.tareas.task.TaskDtos.TaskResponse;
import es.ematiz.tareas.task.TaskDtos.UpdateTaskRequest;
import es.ematiz.tareas.user.User;
import es.ematiz.tareas.user.UserRepository;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository tasks;
    private final UserRepository users;

    public TaskService(TaskRepository tasks, UserRepository users) {
        this.tasks = tasks;
        this.users = users;
    }

    void validateTask(String title, String status, String priority, Long userId) {
        if (title != null) {
            if (title.trim().isEmpty()) {
                throw new InvalidInput("El título no puede estar vacío");
            } else {
                if (title.length() > 120) {
                    throw new InvalidInput("El título no puede superar los 120 caracteres");
                }
            }
        }
        if (status != null) {
            if (!status.equals("pendiente")) {
                if (!status.equals("en_curso")) {
                    if (!status.equals("completada")) {
                        throw new InvalidInput("Estado no válido: " + status);
                    }
                }
            }
        }
        if (priority != null) {
            if (!priority.equals("baja") && !priority.equals("media") && !priority.equals("alta")) {
                throw new InvalidInput("Prioridad no válida: " + priority);
            }
        }
        if (userId != null) {
            if (!users.existsById(userId)) {
                throw new InvalidInput("El usuario " + userId + " no existe");
            }
        }
    }

    @Transactional(readOnly = true)
    public TaskPage list(int page, int size, Long userId) {
        if (page < 1) {
            throw new InvalidInput("page debe ser 1 o mayor");
        }
        if (size < 1 || size > 100) {
            throw new InvalidInput("size debe estar entre 1 y 100");
        }
        if (userId != null) {
            Page<Task> result = tasks.findByUserId(
                    userId, PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")));
            return new TaskPage(
                    result.getContent().stream().map(TaskResponse::from).toList(),
                    result.getTotalElements(),
                    page,
                    size);
        } else {
            Page<Task> result =
                    tasks.findAll(PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")));
            return new TaskPage(
                    result.getContent().stream().map(TaskResponse::from).toList(),
                    result.getTotalElements(),
                    page,
                    size);
        }
    }

    @Transactional(readOnly = true)
    public TaskResponse get(Long id) {
        return TaskResponse.from(find(id));
    }

    @Transactional
    public TaskResponse create(CreateTaskRequest request) {
        if (request.title() == null) {
            throw new InvalidInput("El título es obligatorio");
        }
        validateTask(request.title(), request.status(), request.priority(), request.userId());
        Task task = new Task(request.title().trim());
        if (request.description() != null) {
            task.setDescription(request.description());
        }
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
        task.setDueDate(request.dueDate());
        if (request.userId() != null) {
            task.setUser(findUser(request.userId()));
        }
        if (task.getStatus().equals("completada")) {
            task.setCompletedAt(Instant.now());
        }
        return TaskResponse.from(tasks.save(task));
    }

    @Transactional
    public TaskResponse update(Long id, UpdateTaskRequest request) {
        Task task = find(id);
        validateTask(request.title(), request.status(), request.priority(), request.userId());

        if (request.title() != null) {
            task.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            task.setDescription(request.description());
        }
        if (request.status() != null) {
            if (request.status().equals("completada") && !task.getStatus().equals("completada")) {
                task.setCompletedAt(Instant.now());
            }
            if (!request.status().equals("completada")) {
                task.setCompletedAt(null);
            }
            task.setStatus(request.status());
        }
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
        task.setDueDate(request.dueDate());
        if (request.userId() != null) {
            task.setUser(findUser(request.userId()));
        }
        return TaskResponse.from(task);
    }

    @Transactional
    public void delete(Long id) {
        tasks.delete(find(id));
    }

    private Task find(Long id) {
        return tasks.findById(id).orElseThrow(() -> new NotFound("Tarea no encontrada"));
    }

    private User findUser(Long id) {
        return users.findById(id).orElseThrow(() -> new InvalidInput("El usuario " + id + " no existe"));
    }
}
