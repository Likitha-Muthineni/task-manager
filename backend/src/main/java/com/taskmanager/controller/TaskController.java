package com.taskmanager.controller;

import com.taskmanager.dto.ApiResponse;
import com.taskmanager.dto.TaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.dto.TaskStatistics;
import com.taskmanager.entity.Task.Priority;
import com.taskmanager.entity.Task.Status;
import com.taskmanager.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
@CrossOrigin(origins = "*")
public class TaskController {
    
    private final TaskService taskService;
    
    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<ApiResponse> createTask(
            @Valid @RequestBody TaskRequest request,
            Authentication authentication) {
        try {
            TaskResponse response = taskService.createTask(request, authentication.getName());
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Task created successfully", response));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping
    @Operation(summary = "Get all tasks for current user")
    public ResponseEntity<ApiResponse> getAllTasks(Authentication authentication) {
        List<TaskResponse> tasks = taskService.getAllTasks(authentication.getName());
        return ResponseEntity.ok(new ApiResponse(true, "Tasks retrieved successfully", tasks));
    }
    
    @GetMapping("/paginated")
    @Operation(summary = "Get tasks with pagination")
    public ResponseEntity<ApiResponse> getTasksPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            Authentication authentication) {
        
        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        
        Page<TaskResponse> tasks = taskService.getTasksPaginated(authentication.getName(), pageable);
        return ResponseEntity.ok(new ApiResponse(true, "Tasks retrieved successfully", tasks));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<ApiResponse> getTaskById(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            TaskResponse task = taskService.getTaskById(id, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Task retrieved successfully", task));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update a task")
    public ResponseEntity<ApiResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request,
            Authentication authentication) {
        try {
            TaskResponse response = taskService.updateTask(id, request, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Task updated successfully", response));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<ApiResponse> deleteTask(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            taskService.deleteTask(id, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Task deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PatchMapping("/{id}/complete")
    @Operation(summary = "Mark task as completed")
    public ResponseEntity<ApiResponse> markAsCompleted(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            TaskResponse response = taskService.markAsCompleted(id, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Task marked as completed", response));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PatchMapping("/{id}/pending")
    @Operation(summary = "Mark task as pending")
    public ResponseEntity<ApiResponse> markAsPending(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            TaskResponse response = taskService.markAsPending(id, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Task marked as pending", response));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/filter/status")
    @Operation(summary = "Filter tasks by status")
    public ResponseEntity<ApiResponse> getTasksByStatus(
            @RequestParam Status status,
            Authentication authentication) {
        List<TaskResponse> tasks = taskService.getTasksByStatus(authentication.getName(), status);
        return ResponseEntity.ok(new ApiResponse(true, "Tasks filtered successfully", tasks));
    }
    
    @GetMapping("/filter/priority")
    @Operation(summary = "Filter tasks by priority")
    public ResponseEntity<ApiResponse> getTasksByPriority(
            @RequestParam Priority priority,
            Authentication authentication) {
        List<TaskResponse> tasks = taskService.getTasksByPriority(authentication.getName(), priority);
        return ResponseEntity.ok(new ApiResponse(true, "Tasks filtered successfully", tasks));
    }
    
    @GetMapping("/filter/category")
    @Operation(summary = "Filter tasks by category")
    public ResponseEntity<ApiResponse> getTasksByCategory(
            @RequestParam String category,
            Authentication authentication) {
        List<TaskResponse> tasks = taskService.getTasksByCategory(authentication.getName(), category);
        return ResponseEntity.ok(new ApiResponse(true, "Tasks filtered successfully", tasks));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search tasks by keyword")
    public ResponseEntity<ApiResponse> searchTasks(
            @RequestParam String keyword,
            Authentication authentication) {
        List<TaskResponse> tasks = taskService.searchTasks(authentication.getName(), keyword);
        return ResponseEntity.ok(new ApiResponse(true, "Tasks searched successfully", tasks));
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "Get task statistics")
    public ResponseEntity<ApiResponse> getTaskStatistics(Authentication authentication) {
        TaskStatistics stats = taskService.getTaskStatistics(authentication.getName());
        return ResponseEntity.ok(new ApiResponse(true, "Statistics retrieved successfully", stats));
    }
}