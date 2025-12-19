package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import com.taskmanager.entity.Task.Priority;
import com.taskmanager.entity.Task.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    List<Task> findByUserId(Long userId);
    Page<Task> findByUserId(Long userId, Pageable pageable);
    List<Task> findByUserIdAndStatus(Long userId, Status status);
    List<Task> findByUserIdAndPriority(Long userId, Priority priority);
    List<Task> findByUserIdAndCategory(Long userId, String category);
    List<Task> findByUserIdAndDueDateBetween(Long userId, LocalDate start, LocalDate end);
    
    @Query("SELECT t FROM Task t WHERE t.user.id = :userId " +
           "AND (LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Task> searchTasks(@Param("userId") Long userId, @Param("keyword") String keyword);
    
    Long countByUserIdAndStatus(Long userId, Status status);
    
    @Query("SELECT t FROM Task t WHERE t.user.id = :userId " +
           "AND t.status != 'COMPLETED' AND t.dueDate < :today")
    List<Task> findOverdueTasks(@Param("userId") Long userId, @Param("today") LocalDate today);
}