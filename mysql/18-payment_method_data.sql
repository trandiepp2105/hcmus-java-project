-- Set UTF-8 encoding for Vietnamese characters
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
-- Insert default payment methods
INSERT INTO `payment_method` (`name`, `provider`, `is_active`, `is_default`, `created_at`) VALUES 
('Thanh toán tiền mặt tại khách sạn', 'CASH', TRUE, TRUE, NOW()),
('Thanh toán qua mã QR', 'QR_CODE', TRUE, FALSE, NOW());