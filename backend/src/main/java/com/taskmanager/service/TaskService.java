package com.taskmanager.service;

import com.taskmanager.dto.TaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.dto.TaskStatistics;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.Task.Priority;
import com.taskmanager.entity.Task.Status;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.exception.UnauthorizedException;
import com.taskmanager.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {
    
    private final TaskRepository taskRepository;
    private final UserService userService;
    private final ModelMapper modelMapper;
    
    public TaskResponse createTask(TaskRequest request, String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        
        Task task = modelMapper.map(request, Task.class);
        task.setUser(user);
        
        if (task.getStatus() == null) {
            task.setStatus(Status.PENDING);
        }
        
        Task savedTask = taskRepository.save(task);
        return modelMapper.map(savedTask, TaskResponse.class);
    }
    
    public TaskResponse updateTask(Long taskId, TaskRequest request, String userEmail) {
        Task task = getTaskByIdAndUser(taskId, userEmail);
        
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setPriority(request.getPriority());
        
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getCategory() != null) {
            task.setCategory(request.getCategory());
        }
        if (request.getReminder() != null) {
            task.setReminder(request.getReminder());
        }
        
        Task updatedTask = taskRepository.save(task);
        return modelMapper.map(updatedTask, TaskResponse.class);
    }
    
    public void deleteTask(Long taskId, String userEmail) {
        Task task = getTaskByIdAndUser(taskId, userEmail);
        taskRepository.delete(task);
    }
    
    public TaskResponse getTaskById(Long taskId, String userEmail) {
        Task task = getTaskByIdAndUser(taskId, userEmail);
        return modelMapper.map(task, TaskResponse.class);
    }
    
    public List<TaskResponse> getAllTasks(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        List<Task> tasks = taskRepository.findByUserId(user.getId());
        return tasks.stream()
                .map(task -> modelMapper.map(task, TaskResponse.class))
                .collect(Collectors.toList());
    }
    
    public Page<TaskResponse> getTasksPaginated(String userEmail, Pageable pageable) {
        User user = userService.getUserByEmail(userEmail);
        Page<Task> tasks = taskRepository.findByUserId(user.getId(), pageable);
        return tasks.map(task -> modelMapper.map(task, TaskResponse.class));
    }
    
    public List<TaskResponse> getTasksByStatus(String userEmail, Status status) {
        User user = userService.getUserByEmail(userEmail);
        List<Task> tasks = taskRepository.findByUserIdAndStatus(user.getId(), status);
        return tasks.stream()
                .map(task -> modelMapper.map(task, TaskResponse.class))
                .collect(Collectors.toList());
    }
    
    public List<TaskResponse> getTasksByPriority(String userEmail, Priority priority) {
        User user = userService.getUserByEmail(userEmail);
        List<Task> tasks = taskRepository.findByUserIdAndPriority(user.getId(), priority);
        return tasks.stream()
                .map(task -> modelMapper.map(task, TaskResponse.class))
                .collect(Collectors.toList());
    }
    
    public List<TaskResponse> getTasksByCategory(String userEmail, String category) {
        User user = userService.getUserByEmail(userEmail);
        List<Task> tasks = taskRepository.findByUserIdAndCategory(user.getId(), category);
        return tasks.stream()
                .map(task -> modelMapper.map(task, TaskResponse.class))
                .collect(Collectors.toList());
    }
    
    public List<TaskResponse> searchTasks(String userEmail, String keyword) {
        User user = userService.getUserByEmail(userEmail);
        List<Task> tasks = taskRepository.searchTasks(user.getId(), keyword);
        return tasks.stream()
                .map(task -> modelMapper.map(task, TaskResponse.class))
                .collect(Collectors.toList());
    }
    
    public TaskResponse markAsCompleted(Long taskId, String userEmail) {
        Task task = getTaskByIdAndUser(taskId, userEmail);
        task.setStatus(Status.COMPLETED);
        Task updatedTask = taskRepository.save(task);
        return modelMapper.map(updatedTask, TaskResponse.class);
    }
    
    public TaskResponse markAsPending(Long taskId, String userEmail) {
        Task task = getTaskByIdAndUser(taskId, userEmail);
        task.setStatus(Status.PENDING);
        Task updatedTask = taskRepository.save(task);
        return modelMapper.map(updatedTask, TaskResponse.class);
    }
    
    public TaskStatistics getTaskStatistics(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        
        Long total = (long) taskRepository.findByUserId(user.getId()).size();
        Long completed = taskRepository.countByUserIdAndStatus(user.getId(), Status.COMPLETED);
        Long pending = taskRepository.countByUserIdAndStatus(user.getId(), Status.PENDING);
        Long inProgress = taskRepository.countByUserIdAndStatus(user.getId(), Status.IN_PROGRESS);
        Long overdue = (long) taskRepository.findOverdueTasks(user.getId(), LocalDate.now()).size();
        
        return new TaskStatistics(total, completed, pending, inProgress, overdue);
    }
    
    private Task getTaskByIdAndUser(Long taskId, String userEmail) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        
        User user = userService.getUserByEmail(userEmail);
        
        if (!task.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have permission to access this task");
        }
        
        return task;
    }
}
