package com.fsd.library.dto.response;

import com.fsd.library.entity.enums.ResourceType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DigitalResourceResponse {

    private Long id;
    private String title;
    private ResourceType resourceType;
    private String category;
    private String urlOrPath;
    private boolean premium;
}
