-- =====================================================
-- Payments Table (Updated)
-- =====================================================

DROP TABLE IF EXISTS `payment`;

CREATE TABLE `payment` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `booking_id` INT NOT NULL,
  `method_id` INT NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `paid_at` DATETIME DEFAULT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  PRIMARY KEY (`id`),
  KEY `FK_payment_booking` (`booking_id`),
  KEY `FK_payment_method` (`method_id`),
  CONSTRAINT `FK_payment_booking` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`),
  CONSTRAINT `FK_payment_method` FOREIGN KEY (`method_id`) REFERENCES `payment_method` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
