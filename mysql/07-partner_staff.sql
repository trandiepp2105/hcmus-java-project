-- =====================================================
-- Partner Staff Junction Table
-- =====================================================

DROP TABLE IF EXISTS `partner_staff`;

CREATE TABLE `partner_staff` (
  `partner_id` INT NOT NULL,
  `user_id` INT NOT NULL,
  `position` VARCHAR(100) DEFAULT NULL,
  `joined_at` DATE DEFAULT NULL,
  PRIMARY KEY (`partner_id`, `user_id`),
  KEY `FK_partner_staff_user` (`user_id`),
  CONSTRAINT `FK_partner_staff_partner` FOREIGN KEY (`partner_id`) REFERENCES `partner` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_partner_staff_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
