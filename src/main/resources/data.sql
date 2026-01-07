-- ==========================================
-- 1. TẠO QUYỀN (ROLES) - Dùng INSERT IGNORE để tránh trùng
-- ==========================================
INSERT IGNORE INTO roles (id, name) VALUES (1, 'ADMIN');
INSERT IGNORE INTO roles (id, name) VALUES (2, 'STAFF');
INSERT IGNORE INTO roles (id, name) VALUES (3, 'USER');

-- ==========================================
-- 2. TẠO TÀI KHOẢN (USERS)
-- ==========================================
INSERT IGNORE INTO users (id, email, password) VALUES (1, 'admin@gmail.com', '{noop}123');
INSERT IGNORE INTO users (id, email, password) VALUES (2, 'staff@gmail.com', '{noop}123');
INSERT IGNORE INTO users (id, email, password) VALUES (3, 'khach@gmail.com', '{noop}123');

-- ==========================================
-- 3. GÁN QUYỀN (USERS_ROLES)
-- ==========================================
INSERT IGNORE INTO users_roles (user_id, role_id) VALUES (1, 1);
INSERT IGNORE INTO users_roles (user_id, role_id) VALUES (2, 2);
INSERT IGNORE INTO users_roles (user_id, role_id) VALUES (3, 3);

-- ==========================================
-- 4. TẠO DỮ LIỆU TOUR MẪU
-- ==========================================
-- Lưu ý: Kiểm tra kỹ tên bảng là 'tour' hay 'tours' (trong hình bạn gửi là 'tours')
INSERT IGNORE INTO tours (id, name, price, destination, description, duration, available_slots, image, transport)
VALUES (1, 'Khám phá Hà Giang Mùa Hoa', 3500000, 'Hà Giang', 'Ngắm hoa tam giác mạch và chinh phục đèo Mã Pí Lèng hùng vĩ.', '3 Ngày 2 Đêm', 20, 'hagiang.jpg', 'Xe giường nằm');

INSERT IGNORE INTO tours (id, name, price, destination, description, duration, available_slots, image, transport)
VALUES (2, 'Nghỉ dưỡng Phú Quốc 5 Sao', 5200000, 'Phú Quốc', 'Tận hưởng bãi biển xanh ngắt và dịch vụ đẳng cấp tại Sunset Sanato.', '4 Ngày 3 Đêm', 15, 'phuquoc.jpg', 'Máy bay');

INSERT IGNORE INTO tours (id, name, price, destination, description, duration, available_slots, image, transport)
VALUES (3, 'Du thuyền Hạ Long Cao Cấp', 2800000, 'Hạ Long', 'Trải nghiệm ngủ đêm trên vịnh và chèo thuyền Kayak.', '2 Ngày 1 Đêm', 10, 'halong.jpg', 'Xe Limousine');

INSERT IGNORE INTO tours (id, name, price, destination, description, duration, available_slots, image, transport)
VALUES (4, 'Săn mây Tà Xùa', 1500000, 'Sơn La', 'Săn mây trên đỉnh gió và thưởng thức đặc sản Tây Bắc.', '2 Ngày 1 Đêm', 25, 'taxua.jpg', 'Xe máy/Ô tô');