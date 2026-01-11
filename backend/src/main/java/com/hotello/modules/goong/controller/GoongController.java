package com.hotello.modules.goong.controller;

import com.hotello.modules.goong.dto.AddressSuggestion;
import com.hotello.modules.goong.dto.PlaceDetail;
import com.hotello.modules.goong.service.GoongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Goong Maps API integration
 * Provides address autocomplete and geocoding endpoints
 */
@RestController
@RequestMapping("/api/places")
@RequiredArgsConstructor
@Tag(name = "Places", description = "Address autocomplete and geocoding APIs powered by Goong.io")
public class GoongController {

    private final GoongService goongService;

    /**
     * Get address autocomplete suggestions
     * Call this API as user types to get real-time suggestions
     */
    @GetMapping("/autocomplete")
    @Operation(summary = "Get address autocomplete suggestions", description = "Returns address suggestions as user types. Minimum 2 characters required.")
    public ResponseEntity<List<AddressSuggestion>> autocomplete(
            @Parameter(description = "User's input text (min 2 characters)") @RequestParam String input,

            @Parameter(description = "Maximum number of suggestions (default: 5, max: 10)") @RequestParam(required = false, defaultValue = "5") Integer limit) {
        // Limit max suggestions to 10
        if (limit > 10) {
            limit = 10;
        }

        List<AddressSuggestion> suggestions = goongService.autocomplete(input, limit);
        return ResponseEntity.ok(suggestions);
    }

    /**
     * Get detailed place information by place ID
     * Returns coordinates and full address
     */
    @GetMapping("/detail/{placeId}")
    @Operation(summary = "Get place details by ID", description = "Returns detailed place information including coordinates. Use place_id from autocomplete response.")
    public ResponseEntity<PlaceDetail> getPlaceDetail(
            @Parameter(description = "Goong place ID from autocomplete response") @PathVariable String placeId) {
        PlaceDetail detail = goongService.getPlaceDetail(placeId);

        if (detail == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(detail);
    }

    /**
     * Geocode an address to get coordinates
     */
    @GetMapping("/geocode")
    @Operation(summary = "Geocode an address", description = "Convert an address string to coordinates (latitude, longitude)")
    public ResponseEntity<PlaceDetail> geocode(
            @Parameter(description = "Address string to geocode") @RequestParam String address) {
        PlaceDetail detail = goongService.geocode(address);

        if (detail == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(detail);
    }

    /**
     * Reverse geocode coordinates to get address
     */
    @GetMapping("/reverse-geocode")
    @Operation(summary = "Reverse geocode coordinates", description = "Convert coordinates to address information")
    public ResponseEntity<PlaceDetail> reverseGeocode(
            @Parameter(description = "Latitude") @RequestParam Double lat,

            @Parameter(description = "Longitude") @RequestParam Double lng) {
        PlaceDetail detail = goongService.reverseGeocode(lat, lng);

        if (detail == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(detail);
    }
}
