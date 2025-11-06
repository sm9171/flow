package org.example.flow.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.flow.domain.CustomExtension;
import org.example.flow.domain.FixedExtension;
import org.example.flow.dto.CustomExtensionRequest;
import org.example.flow.dto.ExtensionListResponse;
import org.example.flow.dto.ExtensionResponse;
import org.example.flow.exception.ExtensionException;
import org.example.flow.repository.CustomExtensionRepository;
import org.example.flow.repository.FixedExtensionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 확장자 관리 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ExtensionService {

    private static final int MAX_CUSTOM_EXTENSIONS = 200;

    private final FixedExtensionRepository fixedExtensionRepository;
    private final CustomExtensionRepository customExtensionRepository;

    /**
     * 모든 확장자 목록 조회
     */
    public ExtensionListResponse getAllExtensions() {
        List<ExtensionResponse> fixedExtensions = fixedExtensionRepository.findAll()
                .stream()
                .map(ExtensionResponse::fromFixed)
                .collect(Collectors.toList());

        List<ExtensionResponse> customExtensions = customExtensionRepository.findAll()
                .stream()
                .map(ExtensionResponse::fromCustom)
                .collect(Collectors.toList());

        return ExtensionListResponse.of(fixedExtensions, customExtensions, MAX_CUSTOM_EXTENSIONS);
    }

    /**
     * 고정 확장자 차단 상태 토글
     */
    @Transactional
    public void toggleFixedExtension(Long id) {
        FixedExtension fixedExtension = fixedExtensionRepository.findById(id)
                .orElseThrow(() -> new ExtensionException("고정 확장자를 찾을 수 없습니다: " + id));

        fixedExtension.toggleBlocked();
        log.info("고정 확장자 차단 상태 변경: {} -> {}",
                fixedExtension.getExtensionName(), fixedExtension.getIsBlocked());
    }

    /**
     * 커스텀 확장자 추가
     */
    @Transactional
    public ExtensionResponse addCustomExtension(CustomExtensionRequest request) {
        String extensionName = request.getExtensionName().toLowerCase();

        // 최대 개수 체크
        long currentCount = customExtensionRepository.count();
        if (currentCount >= MAX_CUSTOM_EXTENSIONS) {
            throw new ExtensionException("커스텀 확장자는 최대 " + MAX_CUSTOM_EXTENSIONS + "개까지만 추가할 수 있습니다");
        }

        // 고정 확장자 중복 체크
        if (fixedExtensionRepository.existsByExtensionName(extensionName)) {
            throw new ExtensionException("이미 고정 확장자로 존재합니다: " + extensionName);
        }

        // 커스텀 확장자 중복 체크
        if (customExtensionRepository.existsByExtensionName(extensionName)) {
            throw new ExtensionException("이미 존재하는 확장자입니다: " + extensionName);
        }

        CustomExtension customExtension = CustomExtension.builder()
                .extensionName(extensionName)
                .build();

        CustomExtension saved = customExtensionRepository.save(customExtension);
        log.info("커스텀 확장자 추가: {}", extensionName);

        return ExtensionResponse.fromCustom(saved);
    }

    /**
     * 커스텀 확장자 삭제
     */
    @Transactional
    public void deleteCustomExtension(Long id) {
        CustomExtension customExtension = customExtensionRepository.findById(id)
                .orElseThrow(() -> new ExtensionException("커스텀 확장자를 찾을 수 없습니다: " + id));

        customExtensionRepository.delete(customExtension);
        log.info("커스텀 확장자 삭제: {}", customExtension.getExtensionName());
    }
}
