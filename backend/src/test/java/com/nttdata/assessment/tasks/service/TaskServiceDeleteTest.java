package com.nttdata.assessment.tasks.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.nttdata.assessment.tasks.domain.Task;
import com.nttdata.assessment.tasks.domain.TaskPriority;
import com.nttdata.assessment.tasks.domain.TaskStatus;
import com.nttdata.assessment.tasks.error.TaskNotFoundException;
import com.nttdata.assessment.tasks.repository.TaskRepository;

// 🎯 CANDIDATE TASK 2 — these fail until delete is implemented.
@SpringBootTest
@Transactional
class TaskServiceDeleteTest {

    @Autowired
    private TaskService service;

    @Autowired
    private TaskRepository taskRepository;

    private Task root;
    private Task child;
    private Task grandchild;
    private Task sibling;

    @BeforeEach
    void setUp() {
        root = save("Root", null);
        child = save("Child", root);
        grandchild = save("Grandchild", child);
        sibling = save("Sibling", root);
    }

    private Task save(String title, Task parent) {
        Task task = new Task(title, "", TaskStatus.TODO, TaskPriority.MEDIUM,
                Instant.parse("2026-01-01T00:00:00Z"), null, null);
        task.setParent(parent);
        return taskRepository.save(task);
    }

    private boolean exists(Task task) {
        return taskRepository.findAll().stream().anyMatch(t -> t.getId().equals(task.getId()));
    }

    @Test
    void deletesALeafTask() {
        service.delete(grandchild.getId());

        assertThat(exists(grandchild)).isFalse();
        assertThat(exists(child)).isTrue();
    }

    @Test
    void deletesTheTaskWithAllItsSubtasks() {
        service.delete(child.getId());

        assertThat(exists(child)).isFalse();
        assertThat(exists(grandchild)).isFalse();
    }

    @Test
    void deletesSubtasksAtAnyDepth() {
        service.delete(root.getId());

        assertThat(exists(root)).isFalse();
        assertThat(exists(child)).isFalse();
        assertThat(exists(grandchild)).isFalse();
        assertThat(exists(sibling)).isFalse();
    }

    @Test
    void keepsTheRestOfTheTree() {
        service.delete(child.getId());

        assertThat(exists(root)).isTrue();
        assertThat(exists(sibling)).isTrue();
    }

    @Test
    void raisesDomainErrorWhenTaskMissing() {
        assertThatThrownBy(() -> service.delete(999_999L))
                .isInstanceOf(TaskNotFoundException.class);
    }
}
