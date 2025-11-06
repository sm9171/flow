package org.example.flow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.flow.domain.CustomExtension;
import org.example.flow.domain.FixedExtension;
import org.example.flow.dto.CustomExtensionRequest;
import org.example.flow.repository.CustomExtensionRepository;
import org.example.flow.repository.FixedExtensionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.restdocs.AutoConfigureRestDocs;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.*;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.*;
import static org.springframework.restdocs.payload.PayloadDocumentation.*;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 확장자 관리 API REST Docs 테스트
 */
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureRestDocs
@Transactional
class ExtensionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FixedExtensionRepository fixedExtensionRepository;

    @Autowired
    private CustomExtensionRepository customExtensionRepository;

    private FixedExtension fixedExtension;
    private CustomExtension customExtension;

    @BeforeEach
    void setUp() {
        // 기존 데이터 정리 및 테스트용 데이터 준비
        customExtensionRepository.deleteAll();

        // 고정 확장자는 DataInitializer에서 이미 생성되므로 조회하여 사용
        fixedExtension = fixedExtensionRepository.findByExtensionName("exe")
                .orElseGet(() -> {
                    FixedExtension newFixed = FixedExtension.builder()
                            .extensionName("exe")
                            .isBlocked(false)
                            .build();
                    return fixedExtensionRepository.save(newFixed);
                });

        customExtension = CustomExtension.builder()
                .extensionName("pdf")
                .build();
        customExtensionRepository.save(customExtension);
    }

    @Test
    @DisplayName("고정 확장자 차단 상태 토글 API")
    void toggleFixedExtension() throws Exception {
        mockMvc.perform(post("/api/extensions/fixed/{id}/toggle", fixedExtension.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").exists())
                .andDo(document("extensions/toggle-fixed",
                        preprocessRequest(prettyPrint()),
                        preprocessResponse(prettyPrint()),
                        pathParameters(
                                parameterWithName("id").description("고정 확장자 ID")
                        ),
                        responseFields(
                                fieldWithPath("success").type(JsonFieldType.BOOLEAN)
                                        .description("성공 여부"),
                                fieldWithPath("message").type(JsonFieldType.STRING)
                                        .description("응답 메시지")
                        )
                ));
    }

    @Test
    @DisplayName("커스텀 확장자 추가 API")
    void addCustomExtension() throws Exception {
        CustomExtensionRequest request = new CustomExtensionRequest();
        request.setExtensionName("zip");

        mockMvc.perform(post("/api/extensions/custom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.data.extensionName").value("zip"))
                .andDo(document("extensions/add-custom",
                        preprocessRequest(prettyPrint()),
                        preprocessResponse(prettyPrint()),
                        requestFields(
                                fieldWithPath("extensionName").type(JsonFieldType.STRING)
                                        .description("추가할 확장자 이름 (영문자, 숫자만 가능, 최대 20자)")
                        ),
                        responseFields(
                                fieldWithPath("success").type(JsonFieldType.BOOLEAN)
                                        .description("성공 여부"),
                                fieldWithPath("message").type(JsonFieldType.STRING)
                                        .description("응답 메시지"),
                                fieldWithPath("data").type(JsonFieldType.OBJECT)
                                        .description("추가된 확장자 정보"),
                                fieldWithPath("data.id").type(JsonFieldType.NUMBER)
                                        .description("확장자 ID"),
                                fieldWithPath("data.extensionName").type(JsonFieldType.STRING)
                                        .description("확장자 이름"),
                                fieldWithPath("data.isBlocked").type(JsonFieldType.BOOLEAN)
                                        .description("차단 여부 (커스텀 확장자는 항상 true)"),
                                fieldWithPath("data.type").type(JsonFieldType.STRING)
                                        .description("확장자 타입 (FIXED 또는 CUSTOM)")
                        )
                ));
    }

    @Test
    @DisplayName("커스텀 확장자 삭제 API")
    void deleteCustomExtension() throws Exception {
        mockMvc.perform(delete("/api/extensions/custom/{id}", customExtension.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").exists())
                .andDo(document("extensions/delete-custom",
                        preprocessRequest(prettyPrint()),
                        preprocessResponse(prettyPrint()),
                        pathParameters(
                                parameterWithName("id").description("삭제할 커스텀 확장자 ID")
                        ),
                        responseFields(
                                fieldWithPath("success").type(JsonFieldType.BOOLEAN)
                                        .description("성공 여부"),
                                fieldWithPath("message").type(JsonFieldType.STRING)
                                        .description("응답 메시지")
                        )
                ));
    }

    @Test
    @DisplayName("커스텀 확장자 추가 실패 - 중복된 확장자")
    void addCustomExtension_Duplicate() throws Exception {
        CustomExtensionRequest request = new CustomExtensionRequest();
        request.setExtensionName("pdf"); // 이미 존재하는 확장자

        mockMvc.perform(post("/api/extensions/custom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").exists())
                .andDo(document("extensions/add-custom-duplicate",
                        preprocessRequest(prettyPrint()),
                        preprocessResponse(prettyPrint()),
                        requestFields(
                                fieldWithPath("extensionName").type(JsonFieldType.STRING)
                                        .description("추가할 확장자 이름")
                        ),
                        responseFields(
                                fieldWithPath("success").type(JsonFieldType.BOOLEAN)
                                        .description("성공 여부 (false)"),
                                fieldWithPath("message").type(JsonFieldType.STRING)
                                        .description("오류 메시지")
                        )
                ));
    }

    @Test
    @DisplayName("커스텀 확장자 추가 실패 - 유효하지 않은 형식")
    void addCustomExtension_InvalidFormat() throws Exception {
        CustomExtensionRequest request = new CustomExtensionRequest();
        request.setExtensionName("invalid@extension"); // 특수문자 포함

        mockMvc.perform(post("/api/extensions/custom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").exists())
                .andDo(document("extensions/add-custom-invalid",
                        preprocessRequest(prettyPrint()),
                        preprocessResponse(prettyPrint()),
                        requestFields(
                                fieldWithPath("extensionName").type(JsonFieldType.STRING)
                                        .description("유효하지 않은 확장자 이름")
                        ),
                        responseFields(
                                fieldWithPath("success").type(JsonFieldType.BOOLEAN)
                                        .description("성공 여부 (false)"),
                                fieldWithPath("message").type(JsonFieldType.STRING)
                                        .description("유효성 검증 오류 메시지")
                        )
                ));
    }
}
