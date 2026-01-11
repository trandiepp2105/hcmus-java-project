-- =====================================================
-- Booking Items Table
-- =====================================================

DROP TABLE IF EXISTS `booking_item`;

CREATE TABLE `booking_item` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `booking_id` INT NOT NULL,
  `room_id` INT NOT NULL,
  `check_in` DATE NOT NULL,
  `check_out` DATE NOT NULL,
  `quantity` INT NOT NULL DEFAULT 1,
  `price` DECIMAL(10,2) NOT NULL,
  `special_requests` TEXT,
  PRIMARY KEY (`id`),
  KEY `FK_booking_item_booking` (`booking_id`),
  KEY `FK_booking_item_room` (`room_id`),
  CONSTRAINT `FK_booking_item_booking` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_booking_item_room` FOREIGN KEY (`room_id`) REFERENCES `room` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
