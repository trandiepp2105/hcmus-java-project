-- =====================================================
-- Roles Table with Initial Data
-- =====================================================

DROP TABLE IF EXISTS `role`;

CREATE TABLE `role` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `role_name` VARCHAR(50) NOT NULL,
  `description` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_role_name` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert default roles
INSERT INTO `role` (`role_name`, `description`) VALUES
('ADMIN', 'System administrator with full access'),
('USER', 'Regular user/customer'),
('PARTNER', 'Hotel partner/owner'),
('STAFF', 'Hotel staff member'),
('CLIENT', 'Standard customer access for booking and viewing history.');
