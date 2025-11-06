-- 고정 확장자 테이블 생성
CREATE TABLE fixed_extensions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    extension_name VARCHAR(10) NOT NULL UNIQUE,
    is_blocked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- 커스텀 확장자 테이블 생성
CREATE TABLE custom_extensions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    extension_name VARCHAR(20) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL
);