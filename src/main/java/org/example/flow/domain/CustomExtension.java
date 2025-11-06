package org.example.flow.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 커스텀 파일 확장자 엔티티
 * 사용자가 추가하는 확장자를 관리 (최대 200개)
 */
@Entity
@Table(name = "custom_extensions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomExtension {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "extension_name", nullable = false, unique = true, length = 20)
    private String extensionName;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public CustomExtension(String extensionName) {
        this.extensionName = extensionName.toLowerCase();
    }
}
