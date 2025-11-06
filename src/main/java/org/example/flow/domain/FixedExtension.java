package org.example.flow.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 고정 파일 확장자 엔티티
 * 7개의 기본 차단 확장자를 관리
 */
@Entity
@Table(name = "fixed_extensions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FixedExtension {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "extension_name", nullable = false, unique = true, length = 10)
    private String extensionName;

    @Column(name = "is_blocked", nullable = false)
    private Boolean isBlocked = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public FixedExtension(String extensionName, Boolean isBlocked) {
        this.extensionName = extensionName.toLowerCase();
        this.isBlocked = isBlocked != null ? isBlocked : false;
    }

    /**
     * 차단 상태를 토글
     */
    public void toggleBlocked() {
        this.isBlocked = !this.isBlocked;
    }
}
