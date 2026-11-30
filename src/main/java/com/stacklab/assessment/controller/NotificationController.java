package com.stacklab.assessment.controller;

import com.stacklab.assessment.dto.response.ApiResponse;
import com.stacklab.assessment.dto.response.NotificationResponse;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "In-app notifications for the authenticated user")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Get my notifications")
    public ApiResponse<PagedResponse<NotificationResponse>> getMyNotifications(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(notificationService.getMyNotifications(
                unreadOnly, PageRequest.of(page, size)));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Count unread notifications")
    public ApiResponse<Map<String, Long>> countUnread() {
        return ApiResponse.ok(Map.of("unreadCount", notificationService.countUnread()));
    }

    @PatchMapping("/{uuid}/read")
    @Operation(summary = "Mark a notification as read")
    public ApiResponse<NotificationResponse> markRead(@PathVariable UUID uuid) {
        return ApiResponse.ok("Notification marked as read", notificationService.markRead(uuid));
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    public ApiResponse<Map<String, Integer>> markAllRead() {
        int count = notificationService.markAllRead();
        return ApiResponse.ok(Map.of("markedRead", count));
    }
}
