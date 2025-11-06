-- 고정 확장자 초기 데이터 삽입
INSERT INTO fixed_extensions (extension_name, is_blocked, created_at, updated_at)
VALUES
    ('bat', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('cmd', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('com', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('cpl', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('exe', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('scr', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('js', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);