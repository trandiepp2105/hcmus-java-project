-- =====================================================
-- Bookings Table
-- =====================================================

DROP TABLE IF EXISTS `booking`;

CREATE TABLE `booking` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `booking_code` VARCHAR(10) NOT NULL UNIQUE,
  `user_id` INT NOT NULL,
  `partner_id` INT NOT NULL,
  `coupon_id` INT DEFAULT NULL,
  `order_date` DATETIME NOT NULL,
  `total_amount` DECIMAL(10,2) NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'UNPAID', -- UNPAID, PAID, CHECKED_IN, CANCELLED, COMPLETED
  `guest_name` VARCHAR(100) DEFAULT NULL,
  `guest_phone` VARCHAR(20) DEFAULT NULL,
  `guest_email` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_booking_user` (`user_id`),
  KEY `FK_booking_partner` (`partner_id`),
  KEY `FK_booking_coupon` (`coupon_id`),
  CONSTRAINT `FK_booking_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `FK_booking_partner` FOREIGN KEY (`partner_id`) REFERENCES `partner` (`id`),
  CONSTRAINT `FK_booking_coupon` FOREIGN KEY (`coupon_id`) REFERENCES `coupon` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
