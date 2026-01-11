package com.hotello.modules.partner.util;

/**
 * Enum representing review categories for hotel ratings
 * Each category represents a specific aspect of the hotel experience
 */
public enum ReviewCategory {
    LOCATION("Vị trí", "Location"),
    SERVICE("Dịch vụ & Tiện ích", "Service & Amenities"),
    ROOM_COMFORT("Tiện nghi phòng", "Room Comfort"),
    CLEANLINESS("Vệ sinh", "Cleanliness"),
    FOOD("Đồ ăn", "Food");

    private final String nameVi;
    private final String nameEn;

    ReviewCategory(String nameVi, String nameEn) {
        this.nameVi = nameVi;
        this.nameEn = nameEn;
    }

    public String getNameVi() {
        return nameVi;
    }

    public String getNameEn() {
        return nameEn;
    }
}
