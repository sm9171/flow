package org.example.flow.repository;

import org.example.flow.domain.CustomExtension;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomExtensionRepository extends JpaRepository<CustomExtension, Long> {

    /**
     * 확장자 이름으로 커스텀 확장자 조회
     */
    Optional<CustomExtension> findByExtensionName(String extensionName);

    /**
     * 확장자 이름 존재 여부 확인
     */
    boolean existsByExtensionName(String extensionName);
}
