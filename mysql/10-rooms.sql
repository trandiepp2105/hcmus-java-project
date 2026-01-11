-- =====================================================
-- Rooms Table
-- =====================================================

DROP TABLE IF EXISTS `room`;

CREATE TABLE `room` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `room_number` VARCHAR(20) NOT NULL,
  `partner_id` INT NOT NULL,
  `room_type_id` INT NOT NULL,
  `room_description` TEXT,
  `status` VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
  `created_date` DATE NOT NULL,
  `last_updated` DATE NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_room_partner_number` (`partner_id`, `room_number`),
  KEY `idx_room_partner` (`partner_id`),
  KEY `idx_room_type` (`room_type_id`),
  KEY `idx_room_status` (`status`),
  CONSTRAINT `FK_room_partner` FOREIGN KEY (`partner_id`) REFERENCES `partner` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_room_roomtype` FOREIGN KEY (`room_type_id`) REFERENCES `room_type` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
