-- =====================================================
-- Transactions Table
-- =====================================================

DROP TABLE IF EXISTS `transaction`;

CREATE TABLE `transaction` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `transaction_id` VARCHAR(255) DEFAULT NULL,
  `payment_id` INT NOT NULL,
  `provider_response` JSON DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `FK_transaction_payment` (`payment_id`),
  KEY `IDX_transaction_id` (`transaction_id`),
  CONSTRAINT `FK_transaction_payment` FOREIGN KEY (`payment_id`) REFERENCES `payment` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
