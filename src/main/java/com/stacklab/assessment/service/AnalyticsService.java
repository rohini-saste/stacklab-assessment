package com.stacklab.assessment.service;

import com.stacklab.assessment.model.enums.Priority;
import com.stacklab.assessment.model.enums.ProjectStatus;
import com.stacklab.assessment.model.enums.TaskStatus;
import com.stacklab.assessment.repository.ProjectRepository;
import com.stacklab.assessment.repository.TaskRepository;
import com.stacklab.assessment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> getSummary() {
        LocalDate today = LocalDate.now();
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalProjects", projectRepository.count());
        summary.put("activeProjects", projectRepository.countActiveProjects());
        summary.put("archivedProjects", projectRepository.countByStatus(ProjectStatus.ARCHIVED));
        summary.put("totalTasks", taskRepository.count());
        summary.put("completedTasks", taskRepository.countByStatus(TaskStatus.COMPLETED));
        summary.put("pendingTasks", taskRepository.countByStatus(TaskStatus.TO_DO)
                + taskRepository.countByStatus(TaskStatus.IN_PROGRESS)
                + taskRepository.countByStatus(TaskStatus.REVIEW));
        summary.put("overdueTasks", taskRepository.countOverdueTasks(today));
        summary.put("activeUsers", userRepository.countActiveUsers());
        return summary;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTasksByStatus() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : taskRepository.countByStatusGrouped()) {
            result.add(Map.of("status", row[0], "count", row[1]));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTasksByPriority() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : taskRepository.countByPriorityGrouped()) {
            result.add(Map.of("priority", row[0], "count", row[1]));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTasksByEmployee() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : taskRepository.countTasksByAssignee()) {
            result.add(Map.of(
                    "userId", row[0],
                    "fullName", row[1],
                    "totalTasks", row[2]
            ));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getCompletionPerformance() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : taskRepository.countCompletedTasksByAssignee()) {
            result.add(Map.of(
                    "userId", row[0],
                    "fullName", row[1],
                    "completedTasks", row[2]
            ));
        }
        return result;
    }
}
