package com.stacklab.assessment.controller;

import com.stacklab.assessment.dto.request.CreateUserRequest;
import com.stacklab.assessment.dto.request.UpdateUserRequest;
import com.stacklab.assessment.dto.response.ApiResponse;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.dto.response.UserResponse;
import com.stacklab.assessment.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management – Admin only")
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a user (Admin)")
    public ApiResponse<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ApiResponse.ok("User created", userService.createUser(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "List all users (Admin/Manager)")
    public ApiResponse<PagedResponse<UserResponse>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort) {
        return ApiResponse.ok(userService.listUsers(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, sort))));
    }

    @GetMapping("/{uuid}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Get user by UUID")
    public ApiResponse<UserResponse> getUser(@PathVariable UUID uuid) {
        return ApiResponse.ok(userService.getUser(uuid));
    }

    @PutMapping("/{uuid}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update user (Admin)")
    public ApiResponse<UserResponse> updateUser(
            @PathVariable UUID uuid,
            @Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.ok("User updated", userService.updateUser(uuid, request));
    }

    @DeleteMapping("/{uuid}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate user (Admin)")
    public ApiResponse<Void> deactivateUser(@PathVariable UUID uuid) {
        userService.deactivateUser(uuid);
        return ApiResponse.ok("User deactivated", null);
    }
}
