-- =====================================================
-- Partner Images Table
-- =====================================================

DROP TABLE IF EXISTS `partner_image`;

CREATE TABLE `partner_image` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `partner_id` INT NOT NULL,
  `image_url` VARCHAR(1000) NOT NULL,
  `is_primary` TINYINT(1) NOT NULL DEFAULT 0,
  `image_caption` VARCHAR(100),
  `image_type` VARCHAR(10),
  `display_order` INT NOT NULL DEFAULT 1,
  `upload_date` DATE NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_partner_image_partner` (`partner_id`),
  KEY `idx_partner_image_primary` (`partner_id`, `is_primary`),
  CONSTRAINT `FK_partner_image_partner` FOREIGN KEY (`partner_id`) REFERENCES `partner` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
