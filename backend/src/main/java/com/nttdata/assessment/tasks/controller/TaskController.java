package com.nttdata.assessment.tasks.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.nttdata.assessment.tasks.dto.TaskResponse;
import com.nttdata.assessment.tasks.dto.UpdateTaskStatusRequest;
import com.nttdata.assessment.tasks.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /** GET /api/tasks — the task forest (root tasks with nested subtasks). */
    @GetMapping
    public List<TaskResponse> findAll() {
        return taskService.findAll();
    }

    /**
     * GET /api/tasks/{id} — a single task with its subtree, or 404 (ProblemDetail).
     */
    @GetMapping("/{id}")
    public TaskResponse findOne(@PathVariable long id) {
        return taskService.findById(id);
    }

    /**
     * PUT /api/tasks/{id}/status — updates a task's status or 404 when missing.
     */
    @PutMapping("/{id}/status")
    public TaskResponse updateStatus(@PathVariable long id,
                                     @Valid @RequestBody UpdateTaskStatusRequest body) {
        return taskService.updateStatus(id, body.status());
    }

    /**
     * DELETE /api/tasks/{id} — deletes a task and its subtasks: 204, or 404 when missing.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        taskService.delete(id);
    }
}
