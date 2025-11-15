package org.example.taskmanagement.repository;

import org.example.taskmanagement.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserId(Long userId);

    List<Task> findByCategoryId(Long categoryId);

    List<Task> findByStatus(Task.TaskStatus status);

    List<Task> findByUserIdAndStatus(Long userId, Task.TaskStatus status);

    @Query("SELECT t FROM Task t WHERE t.user.id = :userId AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:categoryId IS NULL OR t.category.id = :categoryId)")
    List<Task> findByUserIdAndOptionalFilters(
            @Param("userId") Long userId,
            @Param("status") Task.TaskStatus status,
            @Param("categoryId") Long categoryId
    );
}
