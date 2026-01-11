package com.hotello.androidclient.dto.partner;

/**
 * Address response DTO for partner address
 */
public class AddressResponse {
    private String provinceName;
    private String wardName;
    private String specificAddress;

    // Constructors
    public AddressResponse() {
    }

    // Getters
    public String getProvinceName() {
        return provinceName;
    }

    public String getWardName() {
        return wardName;
    }

    public String getSpecificAddress() {
        return specificAddress;
    }

    // Setters
    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public void setSpecificAddress(String specificAddress) {
        this.specificAddress = specificAddress;
    }

    /**
     * Get full formatted address
     */
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();
        if (specificAddress != null && !specificAddress.isEmpty()) {
            sb.append(specificAddress);
        }
        if (wardName != null && !wardName.isEmpty()) {
            if (sb.length() > 0)
                sb.append(", ");
            sb.append(wardName);
        }
        if (provinceName != null && !provinceName.isEmpty()) {
            if (sb.length() > 0)
                sb.append(", ");
            sb.append(provinceName);
        }
        return sb.toString();
    }
}
