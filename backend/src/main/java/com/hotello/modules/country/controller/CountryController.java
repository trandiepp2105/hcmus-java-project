package com.hotello.modules.country.controller;

import com.hotello.common.response.ApiResponse;
import com.hotello.modules.country.dto.CountryDTO;
import com.hotello.modules.country.service.CountryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller for country data
 */
@RestController
@RequestMapping("/api/countries")
public class CountryController {

    private final CountryService countryService;

    public CountryController(CountryService countryService) {
        this.countryService = countryService;
    }

    /**
     * Get all countries with dial codes
     * 
     * @return List of countries
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CountryDTO>>> getAllCountries() {
        List<CountryDTO> countries = countryService.getAllCountries();
        return ResponseEntity.ok(ApiResponse.success(countries, "Countries fetched successfully"));
    }
}
