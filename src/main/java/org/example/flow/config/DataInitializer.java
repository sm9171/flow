package org.example.flow.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.flow.domain.FixedExtension;
import org.example.flow.repository.FixedExtensionRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 애플리케이션 시작 시 고정 확장자 데이터 초기화
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final FixedExtensionRepository fixedExtensionRepository;

    // 고정 확장자 7개
    private static final List<String> FIXED_EXTENSIONS = Arrays.asList(
            "bat", "cmd", "com", "cpl", "exe", "scr", "js"
    );

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("고정 확장자 데이터 초기화 시작");

        FIXED_EXTENSIONS.forEach(extensionName -> {
            if (!fixedExtensionRepository.existsByExtensionName(extensionName)) {
                FixedExtension fixedExtension = FixedExtension.builder()
                        .extensionName(extensionName)
                        .isBlocked(false)
                        .build();
                fixedExtensionRepository.save(fixedExtension);
                log.info("고정 확장자 추가: {}", extensionName);
            }
        });

        log.info("고정 확장자 데이터 초기화 완료");
    }
}
