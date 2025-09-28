package com.kaiburr.taskrunner.service;

import com.kaiburr.taskrunner.executor.K8sOrLocalExecutor;
import com.kaiburr.taskrunner.model.Task;
import com.kaiburr.taskrunner.model.TaskExecution;
import com.kaiburr.taskrunner.repository.TaskRepository;
import com.kaiburr.taskrunner.util.CommandValidator;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public List<Task> findAll() { return repo.findAll(); }

    public Optional<Task> findById(String id) { return repo.findById(id); }

    public List<Task> findByName(String q) { return repo.findByNameContainingIgnoreCase(q); }

    public Task save(Task t) {
        if (!CommandValidator.isSafe(t.getCommand())) {
            throw new IllegalArgumentException("Command contains disallowed characters or is empty");
        }
        return repo.save(t);
    }

    public void delete(String id) { repo.deleteById(id); }

    public TaskExecution runTask(String id) throws Exception {
        Task task = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("No task with id: " + id));
        String cmd = task.getCommand();
        if (!CommandValidator.isSafe(cmd)) throw new IllegalArgumentException("Command is not safe to execute");

        Date start = new Date();
        String output = K8sOrLocalExecutor.runCommand(cmd);
        Date end = new Date();

        TaskExecution exec = new TaskExecution(start, end, output);
        task.getTaskExecutions().add(exec);
        repo.save(task);
        return exec;
    }
}
