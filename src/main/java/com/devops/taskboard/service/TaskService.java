package com.devops.taskboard.service;

import com.devops.taskboard.model.Task;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

//testing

@Service
public class TaskService {

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public TaskService() {
        create("Deploy app", "Set up CI/CD pipeline and deploy to staging");
        create("Write Dockerfile", "Containerize the Spring Boot application");
        create("Add monitoring", "Configure health checks and logs");
    }

    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Task create(String title, String description) {
        Long id = idCounter.getAndIncrement();
        Task task = new Task(id, title, description, false);
        tasks.put(id, task);
        return task;
    }

    public Optional<Task> toggleDone(Long id) {
        Task task = tasks.get(id);
        if (task == null) {
            return Optional.empty();
        }
        task.setDone(!task.isDone());
        return Optional.of(task);
    }

    public boolean delete(Long id) {
        return tasks.remove(id) != null;
    }

    public Map<String, Object> getStats() {
        long total = tasks.size();
        long done = tasks.values().stream().filter(Task::isDone).count();
        long pending = total - done;
        return Map.of(
                "total", total,
                "done", done,
                "pending", pending
        );
    }
}
