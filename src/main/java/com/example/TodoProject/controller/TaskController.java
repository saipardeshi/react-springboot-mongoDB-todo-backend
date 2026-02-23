package com.example.TodoProject.controller;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.TodoProject.entity.Task;
import com.example.TodoProject.entity.User;
import com.example.TodoProject.repo.UserRepository;
import com.example.TodoProject.service.TaskService;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"}, allowCredentials = "true")
public class TaskController {

    private final TaskService taskService;
    private final UserRepository userRepo;

    public TaskController(TaskService taskService, UserRepository userRepo) {
        this.taskService = taskService;
        this.userRepo = userRepo;
    }

    // ✅ GET all tasks - everyone can read all tasks
    @GetMapping("/getAll")
    public List<Map<String, Object>> getAllTasks() {
        List<Task> tasks = taskService.getAllTask();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Task t : tasks) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", t.getId());
            map.put("title", t.getTitle());
            map.put("description", t.getDescription());
            map.put("completed", t.getCompleted());
            map.put("userId", t.getUserId());
            if (t.getUserId() != null) {
                User user = userRepo.findById(t.getUserId()).orElse(null);
                map.put("username", user != null ? user.getUsername() : null);
            } else {
                map.put("username", null);
            }
            response.add(map);
        }
        return response;
    }

    // ✅ CREATE task - saves userId from JWT token automatically
    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody Task task) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepo.findByUsername(username).orElse(null);
        if (user != null) {
            task.setUserId(user.getId());
        }
        return ResponseEntity.ok(taskService.saveTask(task));
    }

    // ✅ UPDATE task - only owner can update
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable String id, @RequestBody Task task) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepo.findByUsername(username).orElse(null);

        Task existing = taskService.getTaskById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        // ✅ Check ownership
        if (user == null || !existing.getUserId().equals(user.getId())) {
            return ResponseEntity.status(403).body("You can only edit your own tasks!");
        }

        return ResponseEntity.ok(taskService.updateTask(id, task));
    }

    // ✅ DELETE task - only owner can delete
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable String id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepo.findByUsername(username).orElse(null);

        Task existing = taskService.getTaskById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        // ✅ Check ownership
        if (user == null || !existing.getUserId().equals(user.getId())) {
            return ResponseEntity.status(403).body("You can only delete your own tasks!");
        }

        taskService.deleteTask(id);
        return ResponseEntity.ok("Task deleted");
    }
}