-- Ensure Merchant 4 is Pending (0) for testing unapproved logic
UPDATE merchant SET status = 0 WHERE id = 4;

-- Add user for Merchant 4 if not exists
INSERT IGNORE INTO sys_user (username, password, nickname, role, merchant_id) 
VALUES ('drt_admin', '$2a$10$K0cOAjhDgVK4vBjxS9ADNuLu3JxtT61kI9823/bG50Wv/1ZzeXCDG', '德仁堂管理员', 'MERCHANT', 4);

-- Ensure some Trace records exist for QA
INSERT IGNORE INTO trace (trace_no, medicine_id, merchant_id, node, operator, operate_time)
VALUES ('TR-QA-TEST-001', 1, 1, 'QA抽检', 'QA_User', NOW());
