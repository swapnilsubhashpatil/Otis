package com.fsd.library.controller;

import com.fsd.library.dto.request.AccessLogRequest;
import com.fsd.library.dto.response.ApiResponse;
import com.fsd.library.dto.response.DigitalAccessLogResponse;
import com.fsd.library.dto.response.DigitalResourceResponse;
import com.fsd.library.service.DigitalResourceService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class DigitalResourceController {

    private final DigitalResourceService digitalResourceService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DigitalResourceResponse>>> listResources() {
        return ResponseEntity.ok(ApiResponse.ok("Digital resources", digitalResourceService.listResources()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DigitalResourceResponse>> getResource(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Resource details", digitalResourceService.getResource(id)));
    }

    @PostMapping("/{id}/access-log")
    public ResponseEntity<ApiResponse<DigitalAccessLogResponse>> logAccess(@PathVariable Long id,
            @RequestBody AccessLogRequest request,
            HttpServletRequest servletRequest) {
        return ResponseEntity.ok(ApiResponse.ok("Access logged", digitalResourceService.logAccess(id, request, servletRequest)));
    }

    @GetMapping("/my/access-history")
    public ResponseEntity<ApiResponse<List<DigitalAccessLogResponse>>> myAccessHistory() {
        return ResponseEntity.ok(ApiResponse.ok("Access history", digitalResourceService.myAccessHistory()));
    }
}
