package com.hotello.androidclient.dto.address;

/**
 * Province response DTO for address selection
 */
public class ProvinceResponse {
    private Integer id;
    private String name;

    // Constructors
    public ProvinceResponse() {
    }

    public ProvinceResponse(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // Setters
    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
