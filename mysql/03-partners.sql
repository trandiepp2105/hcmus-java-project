-- =====================================================
-- Partners Table (with embedded address from Goong.io)
-- =====================================================

DROP TABLE IF EXISTS `partner`;

CREATE TABLE `partner` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `partner_name` VARCHAR(255) NOT NULL,
  `description` TEXT,
  `contact_email` VARCHAR(255) NOT NULL,
  `contact_phone` VARCHAR(20) NOT NULL,
  `status` VARCHAR(50) NOT NULL DEFAULT 'PENDING',
  `created_at` DATE DEFAULT NULL,
  
  -- Address fields from Goong.io API
  `full_address` VARCHAR(500) DEFAULT NULL,
  `place_id` VARCHAR(500) DEFAULT NULL,
  `latitude` DECIMAL(10,8) DEFAULT NULL,
  `longitude` DECIMAL(11,8) DEFAULT NULL,
  `province` VARCHAR(100) DEFAULT NULL,
  `district` VARCHAR(100) DEFAULT NULL,
  `ward` VARCHAR(100) DEFAULT NULL,
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_partner_email` (`contact_email`),
  INDEX `idx_partner_location` (`latitude`, `longitude`),
  INDEX `idx_partner_province` (`province`),
  INDEX `idx_partner_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
