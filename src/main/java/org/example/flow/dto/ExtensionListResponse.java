package org.example.flow.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * 확장자 목록 응답 DTO
 */
@Getter
@Builder
public class ExtensionListResponse {
    private List<ExtensionResponse> fixedExtensions;
    private List<ExtensionResponse> customExtensions;
    private int currentCustomCount;
    private int maxCustomCount;

    public static ExtensionListResponse of(
            List<ExtensionResponse> fixedExtensions,
            List<ExtensionResponse> customExtensions,
            int maxCustomCount) {
        return ExtensionListResponse.builder()
                .fixedExtensions(fixedExtensions)
                .customExtensions(customExtensions)
                .currentCustomCount(customExtensions.size())
                .maxCustomCount(maxCustomCount)
                .build();
    }
}
