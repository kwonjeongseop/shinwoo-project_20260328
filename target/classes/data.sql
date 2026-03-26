-- 관리자 계정 (비밀번호: admin1234!)
INSERT INTO member (id, user_id, password, name, email, phone, dept, position, role, status, created_at)
VALUES (1, 'admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '관리자', 'admin@shinwoo.or.kr', '010-0000-0000', '관리부', '관리자', 'ROLE_ADMIN', 'ACTIVE', CURRENT_TIMESTAMP);
-- 테스트 회원 (비밀번호: password)
INSERT INTO member (id, user_id, password, name, email, phone, dept, position, role, status, created_at)
VALUES (2, 'testuser', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '테스트', 'test@shinwoo.or.kr', '010-1234-5678', '정보기술부', '주임', 'ROLE_USER', 'ACTIVE', CURRENT_TIMESTAMP);