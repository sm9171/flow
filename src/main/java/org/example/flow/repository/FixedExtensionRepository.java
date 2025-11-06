package org.example.flow.repository;

import org.example.flow.domain.FixedExtension;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FixedExtensionRepository extends JpaRepository<FixedExtension, Long> {

    /**
     * 확장자 이름으로 고정 확장자 조회
     */
    Optional<FixedExtension> findByExtensionName(String extensionName);

    /**
     * 확장자 이름 존재 여부 확인
     */
    boolean existsByExtensionName(String extensionName);
}
