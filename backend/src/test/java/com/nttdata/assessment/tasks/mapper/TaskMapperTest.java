package com.nttdata.assessment.tasks.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.nttdata.assessment.tasks.domain.Task;
import com.nttdata.assessment.tasks.domain.TaskPriority;
import com.nttdata.assessment.tasks.domain.TaskStatus;
import com.nttdata.assessment.tasks.dto.TaskResponse;

class TaskMapperTest {

    private final TaskMapper mapper = new TaskMapper();

    private static Task task(long id, String title, Task parent) {
        Task task = new Task(title, "", TaskStatus.TODO, TaskPriority.MEDIUM,
                Instant.parse("2026-01-01T00:00:00Z"), null, null);
        ReflectionTestUtils.setField(task, "id", id);
        task.setParent(parent);
        return task;
    }

    private static List<Task> flatRows() {
        Task t1 = task(1, "Task 1", null);
        Task t2 = task(2, "Task 2", t1);
        Task t3 = task(3, "Task 3", t2);
        Task t4 = task(4, "Task 4", t1);
        Task t5 = task(5, "Task 5", null);
        return List.of(t3, t5, t1, t4, t2);
    }

    @Test
    void toForestReturnsRootTasks() {
        List<TaskResponse> forest = mapper.toForest(flatRows());

        assertThat(forest).extracting(TaskResponse::id).containsExactlyInAnyOrder(1L, 5L);
    }

    @Test
    void toForestNestsSubtasks() {
        TaskResponse root = byId(mapper.toForest(flatRows()), 1L);

        assertThat(root.subtasks()).extracting(TaskResponse::id).containsExactlyInAnyOrder(2L, 4L);
        assertThat(byId(root.subtasks(), 2L).subtasks())
                .extracting(TaskResponse::id).containsExactly(3L);
    }

    @Test
    void leafTasksHaveNoSubtasks() {
        TaskResponse root = byId(mapper.toForest(flatRows()), 1L);
        TaskResponse leaf = byId(byId(root.subtasks(), 2L).subtasks(), 3L);

        assertThat(leaf.subtasks()).isEmpty();
        assertThat(byId(mapper.toForest(flatRows()), 5L).subtasks()).isEmpty();
    }

    @Test
    void toSubtreeReturnsTheGivenTaskWithItsSubtasks() {
        List<Task> rows = flatRows();
        Task task2 = rows.stream().filter(t -> t.getId() == 2L).findFirst().orElseThrow();

        TaskResponse subtree = mapper.toSubtree(task2, rows);

        assertThat(subtree.id()).isEqualTo(2L);
        assertThat(subtree.subtasks()).extracting(TaskResponse::id).containsExactly(3L);
    }

    @Test
    void taskWithoutIdHasNoSubtasks() {
        Task unsaved = new Task("new", "", TaskStatus.TODO, TaskPriority.LOW,
                Instant.parse("2026-01-01T00:00:00Z"), null, null);

        TaskResponse response = mapper.toSubtree(unsaved, List.of());

        assertThat(response.id()).isNull();
        assertThat(response.subtasks()).isEmpty();
    }

    private static TaskResponse byId(List<TaskResponse> tasks, long id) {
        return tasks.stream().filter(t -> t.id() == id).findFirst().orElseThrow();
    }
}
