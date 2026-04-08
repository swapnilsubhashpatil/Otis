package com.fsd.library.service;

import com.fsd.library.dto.request.AccessLogRequest;
import com.fsd.library.dto.response.DigitalAccessLogResponse;
import com.fsd.library.dto.response.DigitalResourceResponse;
import com.fsd.library.entity.DigitalAccessLog;
import com.fsd.library.entity.DigitalResource;
import com.fsd.library.entity.User;
import com.fsd.library.exception.AppException;
import com.fsd.library.repository.DigitalAccessLogRepository;
import com.fsd.library.repository.DigitalResourceRepository;
import com.fsd.library.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DigitalResourceService {

    private final DigitalResourceRepository digitalResourceRepository;
    private final DigitalAccessLogRepository digitalAccessLogRepository;
    private final AuthUtil authUtil;

    public List<DigitalResourceResponse> listResources() {
        return digitalResourceRepository.findAll().stream().map(this::toResourceResponse).toList();
    }

    public DigitalResourceResponse getResource(Long id) {
        DigitalResource resource = digitalResourceRepository.findById(id)
                .orElseThrow(() -> new AppException("Resource not found", HttpStatus.NOT_FOUND));
        return toResourceResponse(resource);
    }

    @Transactional
    public DigitalAccessLogResponse logAccess(Long resourceId, AccessLogRequest request, HttpServletRequest servletRequest) {
        User user = authUtil.getCurrentUser();
        DigitalResource resource = digitalResourceRepository.findById(resourceId)
                .orElseThrow(() -> new AppException("Resource not found", HttpStatus.NOT_FOUND));

        DigitalAccessLog log = new DigitalAccessLog();
        log.setUser(user);
        log.setResource(resource);
        log.setAccessedAt(LocalDateTime.now());
        log.setSessionDurationSec(request.getSessionDurationSec());
        log.setDeviceType(request.getDeviceType());
        log.setIpAddress(servletRequest.getRemoteAddr());
        log.setUserAgent(servletRequest.getHeader("User-Agent"));

        digitalAccessLogRepository.save(log);
        return toLogResponse(log);
    }

    public List<DigitalAccessLogResponse> myAccessHistory() {
        User user = authUtil.getCurrentUser();
        return digitalAccessLogRepository.findByUserIdOrderByAccessedAtDesc(user.getId()).stream()
                .map(this::toLogResponse)
                .toList();
    }

    private DigitalResourceResponse toResourceResponse(DigitalResource resource) {
        return DigitalResourceResponse.builder()
                .id(resource.getId())
                .title(resource.getTitle())
                .resourceType(resource.getResourceType())
                .category(resource.getCategory())
                .urlOrPath(resource.getUrlOrPath())
                .premium(resource.isPremium())
                .build();
    }

    private DigitalAccessLogResponse toLogResponse(DigitalAccessLog log) {
        return DigitalAccessLogResponse.builder()
                .id(log.getId())
                .resourceId(log.getResource().getId())
                .resourceTitle(log.getResource().getTitle())
                .accessedAt(log.getAccessedAt())
                .sessionDurationSec(log.getSessionDurationSec())
                .deviceType(log.getDeviceType())
                .build();
    }
}
