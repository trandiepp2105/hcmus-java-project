package com.hotello.androidclient.dto.country;

/**
 * DTO for country with dial code
 */
public class CountryResponse {
    private String name;
    private String code; // Country code (VN, US, etc.)
    private String dialCode; // Phone dial code (+84, +1, etc.)
    private String flag; // Flag emoji

    public CountryResponse() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDialCode() {
        return dialCode;
    }

    public void setDialCode(String dialCode) {
        this.dialCode = dialCode;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public String getDisplayName() {
        return name + " (" + code + ")";
    }
}
