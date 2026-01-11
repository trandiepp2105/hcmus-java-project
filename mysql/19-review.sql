-- =====================================================
-- Table: review
-- Description: Customer reviews for hotel partners
-- =====================================================

CREATE TABLE IF NOT EXISTS review (
    id INT AUTO_INCREMENT PRIMARY KEY,
    
    -- Foreign Keys
    booking_id INT NOT NULL,
    partner_id INT NOT NULL,
    user_id INT NOT NULL,
    
    -- Overall rating (1-5 stars)
    overall_rating TINYINT NOT NULL CHECK (overall_rating >= 1 AND overall_rating <= 5),
    
    -- Review content
    comment TEXT NULL,
    
    -- Privacy option
    is_anonymous BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Timestamps
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT fk_review_booking FOREIGN KEY (booking_id) 
        REFERENCES booking(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_partner FOREIGN KEY (partner_id) 
        REFERENCES partner(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_user FOREIGN KEY (user_id) 
        REFERENCES user(id) ON DELETE CASCADE,
    
    -- Ensure one review per booking
    CONSTRAINT uk_review_booking UNIQUE (booking_id),
    
    -- Indexes
    INDEX idx_review_partner (partner_id),
    INDEX idx_review_user (user_id),
    INDEX idx_review_rating (overall_rating),
    INDEX idx_review_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: review_category_rating
-- Description: Ratings for specific aspects (location, service, etc.)
-- =====================================================

CREATE TABLE IF NOT EXISTS review_category_rating (
    id INT AUTO_INCREMENT PRIMARY KEY,
    
    -- Foreign Key
    review_id INT NOT NULL,
    
    -- Category (hardcoded enum)
    category ENUM('LOCATION', 'SERVICE', 'ROOM_COMFORT', 'CLEANLINESS', 'FOOD') NOT NULL,
    
    -- Rating for this category (1-5 stars)
    rating TINYINT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    
    -- Constraints
    CONSTRAINT fk_category_rating_review FOREIGN KEY (review_id) 
        REFERENCES review(id) ON DELETE CASCADE,
    
    -- Ensure one rating per category per review
    CONSTRAINT uk_review_category UNIQUE (review_id, category),
    
    -- Indexes
    INDEX idx_category_rating_review (review_id),
    INDEX idx_category_rating_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: review_media
-- Description: Images/Videos attached to reviews (max 10)
-- =====================================================

CREATE TABLE IF NOT EXISTS review_media (
    id INT AUTO_INCREMENT PRIMARY KEY,
    
    -- Foreign Key
    review_id INT NOT NULL,
    
    -- Media info
    media_url VARCHAR(500) NOT NULL,
    media_type ENUM('IMAGE', 'VIDEO') NOT NULL DEFAULT 'IMAGE',
    
    -- Display order
    display_order TINYINT NOT NULL DEFAULT 0,
    
    -- Timestamps
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT fk_media_review FOREIGN KEY (review_id) 
        REFERENCES review(id) ON DELETE CASCADE,
    
    -- Indexes
    INDEX idx_media_review (review_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Category Descriptions:
-- LOCATION     - Vị trí
-- SERVICE      - Dịch vụ & Tiện ích  
-- ROOM_COMFORT - Tiện nghi phòng
-- CLEANLINESS  - Vệ sinh
-- FOOD         - Đồ ăn (optional)
-- =====================================================
