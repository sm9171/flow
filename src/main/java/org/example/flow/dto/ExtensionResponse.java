package org.example.flow.dto;

import lombok.Builder;
import lombok.Getter;
import org.example.flow.domain.CustomExtension;
import org.example.flow.domain.FixedExtension;

/**
 * 확장자 응답 DTO
 */
@Getter
@Builder
public class ExtensionResponse {
    private Long id;
    private String extensionName;
    private Boolean isBlocked;
    private String type; // "FIXED" or "CUSTOM"

    public static ExtensionResponse fromFixed(FixedExtension fixed) {
        return ExtensionResponse.builder()
                .id(fixed.getId())
                .extensionName(fixed.getExtensionName())
                .isBlocked(fixed.getIsBlocked())
                .type("FIXED")
                .build();
    }

    public static ExtensionResponse fromCustom(CustomExtension custom) {
        return ExtensionResponse.builder()
                .id(custom.getId())
                .extensionName(custom.getExtensionName())
                .isBlocked(true)
                .type("CUSTOM")
                .build();
    }
}
