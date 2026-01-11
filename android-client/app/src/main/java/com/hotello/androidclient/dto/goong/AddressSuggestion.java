package com.hotello.androidclient.dto.goong;

/**
 * Response DTO for Goong address autocomplete
 * Matches backend AddressSuggestion structure
 */
public class AddressSuggestion {
    private String placeId;
    private String description;
    private String mainText;
    private String secondaryText;
    private String province;
    private String district;
    private String commune;

    // Getters and Setters
    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMainText() {
        return mainText;
    }

    public void setMainText(String mainText) {
        this.mainText = mainText;
    }

    public String getSecondaryText() {
        return secondaryText;
    }

    public void setSecondaryText(String secondaryText) {
        this.secondaryText = secondaryText;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getCommune() {
        return commune;
    }

    public void setCommune(String commune) {
        this.commune = commune;
    }

    public Long getHotelCount() {
        return hotelCount;
    }

    public void setHotelCount(Long hotelCount) {
        this.hotelCount = hotelCount;
    }

    private Long hotelCount;
}
