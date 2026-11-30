package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.response.ActivityLogResponse;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final ActivityLogMapper activityLogMapper;

    @Transactional(readOnly = true)
    public PagedResponse<ActivityLogResponse> getLogsForEntity(
            String entityType, Long entityId, Pageable pageable) {
        return PagedResponse.of(
                activityLogRepository
                        .findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId, pageable)
                        .map(activityLogMapper::toResponse));
    }
}
