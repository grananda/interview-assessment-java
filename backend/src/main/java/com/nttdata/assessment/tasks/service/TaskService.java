package com.nttdata.assessment.tasks.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nttdata.assessment.tasks.domain.Task;
import com.nttdata.assessment.tasks.domain.TaskStatus;
import com.nttdata.assessment.tasks.dto.TaskResponse;
import com.nttdata.assessment.tasks.error.TaskNotFoundException;
import com.nttdata.assessment.tasks.mapper.TaskMapper;
import com.nttdata.assessment.tasks.repository.TaskRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    /** Returns the whole task forest: root tasks with their subtasks nested. */
    @Transactional(readOnly = true)
    public List<TaskResponse> findAll() {
        return taskMapper.toForest(taskRepository.findAll());
    }

    /**
     * Returns a single task with its subtree, or raises a domain error when it
     * does not exist.
     */
    @Transactional(readOnly = true)
    public TaskResponse findById(long id) {
        Task root = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        return taskMapper.toSubtree(root, taskRepository.findAll());
    }

    /**
     * 🎯 CANDIDATE TASK 1 — update a task's status.
     *
     * <p>Implement it so it:
     * <ul>
     *   <li>loads the task by id (see {@link #findById(long)} for the pattern),</li>
     *   <li>raises {@link TaskNotFoundException} when it does not exist,</li>
     *   <li>updates the status, persists it and returns the mapped {@link TaskResponse}.</li>
     * </ul>
     * The repository, entity setter, DTO, mapper and exception already exist.
     */
    @Transactional
    public TaskResponse updateStatus(long id, TaskStatus status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        task.setStatus(status);
        taskRepository.save(task);

        return taskMapper.toSubtree(task, taskRepository.findAll());
    }

    /**
     * 🎯 CANDIDATE TASK 2 — delete a task.
     *
     * <p>Implement it so it:
     * <ul>
     *   <li>raises {@link TaskNotFoundException} when the task does not exist,</li>
     *   <li>deletes the task together with all its subtasks, at any depth,</li>
     *   <li>runs as a single transaction: either everything is deleted or nothing is.</li>
     * </ul>
     */
    @Transactional
    public void delete(long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        deleteWithSubtasks(task);
    }

    private void deleteWithSubtasks(Task task) {
        taskRepository.findByParent(task).forEach(this::deleteWithSubtasks);
        taskRepository.delete(task);
    }
}
