package com.hotello.modules.country.dto;

/**
 * DTO for country information with calling code
 */
public class CountryDTO {
    private String name;
    private String code; // Country code (VN, US, etc.)
    private String dialCode; // Phone dial code (+84, +1, etc.)
    private String flag; // Flag emoji or URL

    public CountryDTO() {
    }

    public CountryDTO(String name, String code, String dialCode, String flag) {
        this.name = name;
        this.code = code;
        this.dialCode = dialCode;
        this.flag = flag;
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
}
