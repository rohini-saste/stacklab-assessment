package com.stacklab.assessment.repository;

import com.stacklab.assessment.model.entity.Task;
import com.stacklab.assessment.model.enums.Priority;
import com.stacklab.assessment.model.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>,
        JpaSpecificationExecutor<Task> {

    Optional<Task> findByUuid(UUID uuid);

    Page<Task> findAllByProjectId(Long projectId, Pageable pageable);

    Page<Task> findAllByAssigneeId(Long assigneeId, Pageable pageable);

    Page<Task> findAllByStatus(TaskStatus status, Pageable pageable);

    Page<Task> findAllByPriority(Priority priority, Pageable pageable);

    // Find tasks past deadline and not completed (for scheduler)
    @Query("""
        SELECT t FROM Task t
        WHERE t.deadline < :today
          AND t.status <> 'COMPLETED'
          AND t.isOverdue = false
        """)
    List<Task> findNewlyOverdueTasks(@Param("today") LocalDate today);

    // Analytics queries
    long countByStatus(TaskStatus status);

    long countByPriority(Priority priority);

    long countByAssigneeId(Long assigneeId);

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.deadline < :today
          AND t.status <> 'COMPLETED'
        """)
    long countOverdueTasks(@Param("today") LocalDate today);

    @Query("""
        SELECT t.assignee.id, t.assignee.fullName, COUNT(t)
        FROM Task t
        WHERE t.assignee IS NOT NULL
        GROUP BY t.assignee.id, t.assignee.fullName
        ORDER BY COUNT(t) DESC
        """)
    List<Object[]> countTasksByAssignee();

    @Query("""
        SELECT t.assignee.id, t.assignee.fullName, COUNT(t)
        FROM Task t
        WHERE t.assignee IS NOT NULL AND t.status = 'COMPLETED'
        GROUP BY t.assignee.id, t.assignee.fullName
        ORDER BY COUNT(t) DESC
        """)
    List<Object[]> countCompletedTasksByAssignee();

    @Query("""
        SELECT t.status, COUNT(t) FROM Task t GROUP BY t.status
        """)
    List<Object[]> countByStatusGrouped();

    @Query("""
        SELECT t.priority, COUNT(t) FROM Task t GROUP BY t.priority
        """)
    List<Object[]> countByPriorityGrouped();

    @Modifying
    @Query("""
        UPDATE Task t SET t.isOverdue = true
        WHERE t.deadline < :today AND t.status <> 'COMPLETED'
        """)
    int markOverdueTasks(@Param("today") LocalDate today);
}
