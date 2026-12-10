package com.nttdata.assessment.tasks.mapper;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.nttdata.assessment.tasks.domain.Task;
import com.nttdata.assessment.tasks.dto.TaskResponse;

/**
 * Maps domain {@link Task} entities to API {@link TaskResponse} DTOs.
 */
@Component
public class TaskMapper {

    /** Key for root tasks. */
    private static final long ROOT = 0L;

    /** Maps all tasks to the root tasks with their subtasks. */
    public List<TaskResponse> toForest(List<Task> allTasks) {
        return childrenOf(ROOT, indexByParentId(allTasks));
    }

    /** Maps a single task with its subtasks. */
    public TaskResponse toSubtree(Task root, List<Task> allTasks) {
        return toResponse(root, indexByParentId(allTasks));
    }

    private Map<Long, List<Task>> indexByParentId(List<Task> allTasks) {
        return allTasks.stream().collect(Collectors.groupingBy(this::parentIdOf));
    }

    private long parentIdOf(Task task) {
        return task.getParent() == null ? ROOT : task.getParent().getId();
    }

    private List<TaskResponse> childrenOf(Long parentId, Map<Long, List<Task>> childrenByParentId) {
        if (parentId == null) {
            return List.of();
        }
        return childrenByParentId.getOrDefault(parentId, List.of()).stream()
                .map(child -> toResponse(child, childrenByParentId))
                .toList();
    }

    private TaskResponse toResponse(Task task, Map<Long, List<Task>> childrenByParentId) {
        List<TaskResponse> subtasks = childrenOf(task.getId(), childrenByParentId);

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getProject() != null ? task.getProject().getName() : null,
                LocalDate.ofInstant(task.getCreatedAt(), ZoneOffset.UTC),
                task.getDueDate(),
                subtasks);
    }
}
