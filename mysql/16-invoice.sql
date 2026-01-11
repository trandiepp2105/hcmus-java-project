-- =====================================================
-- Invoices Table
-- =====================================================

DROP TABLE IF EXISTS `invoice`;

CREATE TABLE `invoice` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `booking_id` INT NOT NULL,
  `payment_id` INT NOT NULL,
  `issue_date` DATETIME NOT NULL,
  `total` DECIMAL(12,2) NOT NULL,
  `tax` DECIMAL(12,2) DEFAULT NULL,
  `file_url` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_invoice_booking` (`booking_id`),
  KEY `FK_invoice_payment` (`payment_id`),
  CONSTRAINT `FK_invoice_booking` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`),
  CONSTRAINT `FK_invoice_payment` FOREIGN KEY (`payment_id`) REFERENCES `payment` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
