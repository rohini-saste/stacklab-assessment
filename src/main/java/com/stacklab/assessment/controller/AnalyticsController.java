package com.stacklab.assessment.controller;

import com.stacklab.assessment.dto.response.ApiResponse;
import com.stacklab.assessment.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
@Tag(name = "Analytics", description = "Reporting and analytics endpoints")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    @Operation(summary = "Overall summary: projects, tasks, overdue counts")
    public ApiResponse<Map<String, Object>> getSummary() {
        return ApiResponse.ok(analyticsService.getSummary());
    }

    @GetMapping("/tasks-by-status")
    @Operation(summary = "Task count grouped by status")
    public ApiResponse<List<Map<String, Object>>> tasksByStatus() {
        return ApiResponse.ok(analyticsService.getTasksByStatus());
    }

    @GetMapping("/tasks-by-priority")
    @Operation(summary = "Task count grouped by priority")
    public ApiResponse<List<Map<String, Object>>> tasksByPriority() {
        return ApiResponse.ok(analyticsService.getTasksByPriority());
    }

    @GetMapping("/tasks-by-employee")
    @Operation(summary = "Task count per employee")
    public ApiResponse<List<Map<String, Object>>> tasksByEmployee() {
        return ApiResponse.ok(analyticsService.getTasksByEmployee());
    }

    @GetMapping("/completion-performance")
    @Operation(summary = "Employee completion performance (completed tasks)")
    public ApiResponse<List<Map<String, Object>>> completionPerformance() {
        return ApiResponse.ok(analyticsService.getCompletionPerformance());
    }
}
