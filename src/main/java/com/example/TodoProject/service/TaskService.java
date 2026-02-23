package com.example.TodoProject.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.TodoProject.entity.Task;
import com.example.TodoProject.repo.TaskRepository;

@Service
public class TaskService {

    @Autowired
    private TaskRepository trepo;

    public List<Task> getTasksByUser(String userId) {
        return trepo.findByUserId(userId);
    }

    public Task saveTask(Task task) {
        return trepo.save(task);
    }

    // ✅ Fixed: also updates title and completed
    public Task updateTask(String id, Task updatedTask) {
        Optional<Task> optionalTask = trepo.findById(id);
        if (optionalTask.isPresent()) {
            Task existingTask = optionalTask.get();
            existingTask.setTitle(updatedTask.getTitle());
            existingTask.setDescription(updatedTask.getDescription());
            existingTask.setCompleted(updatedTask.getCompleted());
            return trepo.save(existingTask);
        } else {
            updatedTask.setId(id);
            return trepo.save(updatedTask);
        }
    }

    public void deleteTask(String id) {
        trepo.deleteById(id);
    }

    public Task getTaskById(String id) {
        return trepo.findById(id).orElse(null);
    }

    public List<Task> getAllTask() {
        return trepo.findAll();
    }
}