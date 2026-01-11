-- =====================================================
-- Room Types Table (Refactored: One-to-Many with Partner)
-- =====================================================

DROP TABLE IF EXISTS `room_type`;

CREATE TABLE `room_type` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `partner_id` INT NOT NULL,
  `type_name` VARCHAR(200) NOT NULL,
  `description` TEXT,
  `base_capacity` INT NOT NULL DEFAULT 2,
  `max_capacity` INT NOT NULL DEFAULT 4,
  `base_price` DECIMAL(15,2) NOT NULL,
  `price` DECIMAL(15,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_roomtype_partner` (`partner_id`),
  CONSTRAINT `FK_roomtype_partner` FOREIGN KEY (`partner_id`) REFERENCES `partner` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Note: Room types are now partner-specific and should be created by each partner
-- No default data inserts
