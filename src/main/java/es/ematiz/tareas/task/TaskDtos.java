package es.ematiz.tareas.task;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class TaskDtos {

    private TaskDtos() {}

    public record CreateTaskRequest(
            String title, String description, String status, String priority, LocalDate dueDate, Long userId) {}

    /** Todos los campos son opcionales: solo se modifican los que se envían. */
    public record UpdateTaskRequest(
            String title, String description, String status, String priority, LocalDate dueDate, Long userId) {}

    public record TaskResponse(
            Long id,
            String title,
            String description,
            String status,
            String priority,
            LocalDate dueDate,
            Long userId,
            Instant createdAt,
            Instant completedAt,
            boolean overdue) {

        public static TaskResponse from(Task task) {
            boolean overdue = false;
            if (task.getDueDate() != null && !task.getStatus().equals("completada")) {
                overdue = task.getDueDate().isBefore(LocalDate.now());
            }
            return new TaskResponse(
                    task.getId(),
                    task.getTitle(),
                    task.getDescription(),
                    task.getStatus(),
                    task.getPriority(),
                    task.getDueDate(),
                    task.getUser() != null ? task.getUser().getId() : null,
                    task.getCreatedAt(),
                    task.getCompletedAt(),
                    overdue);
        }
    }

    public record TaskPage(List<TaskResponse> items, long total, int page, int size) {}
}
