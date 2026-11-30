package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.response.NotificationResponse;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.exception.ResourceNotFoundException;
import com.stacklab.assessment.model.entity.Notification;
import com.stacklab.assessment.model.entity.User;
import com.stacklab.assessment.repository.NotificationRepository;
import com.stacklab.assessment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponse> getMyNotifications(boolean unreadOnly, Pageable pageable) {
        User me = securityUtils.getCurrentUser();
        var page = unreadOnly
                ? notificationRepository.findAllByUserIdAndIsRead(me.getId(), false, pageable)
                : notificationRepository.findAllByUserIdOrderByCreatedAtDesc(me.getId(), pageable);
        return PagedResponse.of(page.map(notificationMapper::toResponse));
    }

    @Transactional
    public NotificationResponse markRead(UUID uuid) {
        Notification n = notificationRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + uuid));
        User me = securityUtils.getCurrentUser();
        if (!n.getUser().getId().equals(me.getId())) {
            throw new com.stacklab.assessment.exception.AccessDeniedException(
                    "Cannot mark another user's notification as read.");
        }
        n.setRead(true);
        return notificationMapper.toResponse(notificationRepository.save(n));
    }

    @Transactional
    public int markAllRead() {
        User me = securityUtils.getCurrentUser();
        return notificationRepository.markAllReadForUser(me.getId());
    }

    @Transactional(readOnly = true)
    public long countUnread() {
        return notificationRepository.countByUserIdAndIsRead(securityUtils.getCurrentUserId(), false);
    }
}
