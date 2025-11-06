package org.example.flow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 커스텀 확장자 추가 요청 DTO
 */
@Getter
@Setter
@NoArgsConstructor
public class CustomExtensionRequest {

    @NotBlank(message = "확장자는 필수입니다")
    @Size(max = 20, message = "확장자는 20자를 초과할 수 없습니다")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "확장자는 영문자와 숫자만 가능합니다")
    private String extensionName;
}
