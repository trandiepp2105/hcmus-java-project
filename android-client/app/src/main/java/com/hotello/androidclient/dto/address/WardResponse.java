package com.hotello.androidclient.dto.address;

/**
 * Ward response DTO for address selection
 */
public class WardResponse {
    private Integer id;
    private String name;
    private Integer provinceId;

    // Constructors
    public WardResponse() {
    }

    public WardResponse(Integer id, String name, Integer provinceId) {
        this.id = id;
        this.name = name;
        this.provinceId = provinceId;
    }

    // Getters
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getProvinceId() {
        return provinceId;
    }

    // Setters
    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setProvinceId(Integer provinceId) {
        this.provinceId = provinceId;
    }

    @Override
    public String toString() {
        return name;
    }
}
