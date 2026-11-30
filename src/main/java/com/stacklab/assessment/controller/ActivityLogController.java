package com.stacklab.assessment.controller;

import com.stacklab.assessment.dto.response.ActivityLogResponse;
import com.stacklab.assessment.dto.response.ApiResponse;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.service.ActivityLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/activity")
@RequiredArgsConstructor
@Tag(name = "Activity Logs", description = "Audit trail for tasks and projects")
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Get activity logs for an entity (TASK or PROJECT)")
    public ApiResponse<PagedResponse<ActivityLogResponse>> getLogs(
            @RequestParam String entityType,
            @RequestParam Long entityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(activityLogService.getLogsForEntity(
                entityType.toUpperCase(), entityId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }
}
