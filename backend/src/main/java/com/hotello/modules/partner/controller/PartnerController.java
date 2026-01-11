package com.hotello.modules.partner.controller;

import com.hotello.modules.partner.dto.request.PartnerCreateRequest;
import com.hotello.modules.partner.dto.response.PartnerResponse;
import com.hotello.modules.partner.service.PartnerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing hotel partners
 * Address information is handled via Goong.io API integration
 */
@RestController
@RequestMapping("/api/v1/partners")
@Tag(name = "Partner (Hotel) Management", description = "APIs for managing hotel partners with Goong.io address integration")
@RequiredArgsConstructor
public class PartnerController {

        private final PartnerService partnerService;
        private final com.hotello.modules.hotel.service.RoomService roomService;
        private final com.hotello.modules.hotel.service.RoomTypeService roomTypeService;
        private final com.hotello.modules.partner.service.ReviewService reviewService;

        @Operation(summary = "Get All Partners", description = """
                        Retrieves a list of all hotel partners registered in the system.

                        **Optional Filtering:**
                        - **status:** Allows filtering by partner status (e.g., 'PENDING', 'ACTIVE', 'INACTIVE').
                        """)
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of partners")
        @GetMapping
        public ResponseEntity<List<PartnerResponse>> getAllPartners(
                        @Parameter(description = "Optional status to filter partners by") @RequestParam(required = false) String status) {
                List<PartnerResponse> partners = partnerService.getAllPartners(status);
                return ResponseEntity.ok(partners);
        }

        @Operation(summary = "Search Partners with Room Pricing", description = """
                        Search for hotel partners by location with room pricing and availability.

                        **Search Options:**
                        - **province:** Filter by province name (case-insensitive, partial match)
                        - **district:** Filter by district name (case-insensitive, partial match)
                        - **status:** Filter by status (default: ACTIVE)
                        - **guestCount:** Number of guests (default: 2) - used to calculate room requirements

                        **Pricing Logic:**
                        - Finds cheapest available room type that can accommodate guest count
                        - Calculates total rooms needed based on max capacity
                        - Includes tax (10% VAT) in total price
                        - Filters out hotels without available rooms
                        - Sorts results by total price ascending

                        **Examples:**
                        - `/api/v1/partners/search?province=Bình Thuận&guestCount=4` - Hotels in Bình Thuận for 4 guests
                        - `/api/v1/partners/search?province=Hà Nội&district=Hoàn Kiếm&guestCount=2` - Hotels in Hoàn Kiếm for 2 guests
                        """)
        @ApiResponse(responseCode = "200", description = "Successfully retrieved matching partners")
        @GetMapping("/search")
        public ResponseEntity<List<PartnerResponse>> searchPartners(
                        @Parameter(description = "Province name to search for") @RequestParam(required = false) String province,
                        @Parameter(description = "District name to search for") @RequestParam(required = false) String district,
                        @Parameter(description = "Partner status (default: ACTIVE)") @RequestParam(required = false, defaultValue = "ACTIVE") String status,
                        @Parameter(description = "Number of guests (default: 2)") @RequestParam(required = false) Integer guestCount,
                        @Parameter(description = "Number of nights (default: 1)") @RequestParam(required = false) Integer nights) {
                List<PartnerResponse> partners = partnerService.searchPartnersWithPricing(province, district, status,
                                guestCount, nights);
                return ResponseEntity.ok(partners);
        }

        @Operation(summary = "Register a New Partner Hotel", description = """
                        Registers a new hotel partner with address information from Goong.io.

                        **Address Options:**
                        - Provide `placeId` from Goong.io autocomplete - coordinates and address will be fetched automatically
                        - Or provide address fields directly: `fullAddress`, `latitude`, `longitude`, `province`, `district`, `ward`

                        **Data Constraints (400 Bad Request):**
                        - **partnerName:** Required, min 2, max 100 characters
                        - **contactEmail:** Required, must be a valid email format
                        - **contactPhone:** Required, must be a 10-digit numerical string

                        **Business Rules:**
                        - **Uniqueness Check (409 Conflict):** Contact email AND phone must be unique
                        - **Default Status:** New partners start with 'PENDING' status
                        """)
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "201", description = "Partner created successfully"),
                        @ApiResponse(responseCode = "400", description = "Invalid input data"),
                        @ApiResponse(responseCode = "409", description = "Contact Email or Phone already exists")
        })
        @PostMapping
        public ResponseEntity<PartnerResponse> createPartner(
                        @Valid @RequestBody PartnerCreateRequest request) {
                PartnerResponse createdPartner = partnerService.createPartner(request);
                return new ResponseEntity<>(createdPartner, HttpStatus.CREATED);
        }

        @Operation(summary = "Get Partner by ID", description = """
                        Retrieves detailed information for a specific hotel partner, including address and coordinates.
                        """)
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Found the partner"),
                        @ApiResponse(responseCode = "404", description = "Partner not found")
        })
        @GetMapping("/{id}")
        public ResponseEntity<PartnerResponse> getPartnerById(
                        @Parameter(description = "ID of the partner", required = true) @PathVariable Integer id) {
                PartnerResponse partner = partnerService.getPartnerById(id);
                return ResponseEntity.ok(partner);
        }

        @Operation(summary = "Update Partner", description = """
                        Updates an existing hotel partner's information including address.

                        **Address Options:**
                        - Provide `placeId` from Goong.io autocomplete for automatic address lookup
                        - Or provide address fields directly
                        """)
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Partner updated successfully"),
                        @ApiResponse(responseCode = "400", description = "Invalid input data"),
                        @ApiResponse(responseCode = "404", description = "Partner not found"),
                        @ApiResponse(responseCode = "409", description = "Contact Email or Phone already exists")
        })
        @PutMapping("/{id}")
        public ResponseEntity<PartnerResponse> updatePartner(
                        @Parameter(description = "ID of the partner", required = true) @PathVariable Integer id,
                        @Valid @RequestBody PartnerCreateRequest request) {
                PartnerResponse updatedPartner = partnerService.updatePartner(id, request);
                return ResponseEntity.ok(updatedPartner);
        }

        @Operation(summary = "Delete Partner", description = "Deletes a hotel partner from the system.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Partner deleted successfully"),
                        @ApiResponse(responseCode = "404", description = "Partner not found")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deletePartner(
                        @Parameter(description = "ID of the partner", required = true) @PathVariable Integer id) {
                partnerService.deletePartner(id);
                return ResponseEntity.noContent().build();
        }

        @Operation(summary = "Find Partners Nearby", description = """
                        Finds hotel partners within a specified radius of given coordinates.
                        Uses Haversine formula to calculate distances.
                        """)
        @ApiResponse(responseCode = "200", description = "Successfully retrieved nearby partners")
        @GetMapping("/nearby")
        public ResponseEntity<List<PartnerResponse>> findPartnersNearby(
                        @Parameter(description = "Latitude", required = true) @RequestParam Double lat,

                        @Parameter(description = "Longitude", required = true) @RequestParam Double lng,

                        @Parameter(description = "Search radius in kilometers (default: 5)") @RequestParam(required = false, defaultValue = "5") Double radiusKm) {
                List<PartnerResponse> partners = partnerService.findPartnersNearby(lat, lng, radiusKm);
                return ResponseEntity.ok(partners);
        }

        @Operation(summary = "Get Rooms by Partner ID", description = """
                        Gets all rooms available for a specific hotel/partner.
                        Returns room details including type, price, capacity, etc.
                        """)
        @ApiResponse(responseCode = "200", description = "Successfully retrieved rooms")
        @GetMapping("/{partnerId}/rooms")
        public ResponseEntity<List<com.hotello.modules.hotel.dto.response.RoomResponseDTO>> getRoomsByPartnerId(
                        @Parameter(description = "Partner/Hotel ID", required = true) @PathVariable Integer partnerId) {
                List<com.hotello.modules.hotel.dto.response.RoomResponseDTO> rooms = roomService
                                .getRoomsByPartnerId(partnerId);
                return ResponseEntity.ok(rooms);
        }

        @Operation(summary = "Get Reviews by Partner ID", description = """
                        Gets all customer reviews for a specific hotel/partner.
                        Includes user information and rating details.
                        """)
        @ApiResponse(responseCode = "200", description = "Successfully retrieved reviews")
        @GetMapping("/{partnerId}/reviews")
        public ResponseEntity<List<com.hotello.modules.partner.dto.response.ReviewResponse>> getReviewsByPartnerId(
                        @Parameter(description = "Partner/Hotel ID", required = true) @PathVariable Integer partnerId) {
                List<com.hotello.modules.partner.dto.response.ReviewResponse> reviews = reviewService
                                .getReviewsByPartnerId(partnerId);
                return ResponseEntity.ok(reviews);
        }

        @Operation(summary = "Get Room Types by Partner ID", description = """
                        Gets all room types available for a specific hotel/partner with availability info.
                        Returns room type details including price, capacity, and available room count.

                        **Availability Logic:**
                        - `availableRoomCount`: Number of rooms with AVAILABLE status
                        - `totalRoomCount`: Total rooms of this type
                        - If `availableRoomCount < 1`, the room type is sold out
                        """)
        @ApiResponse(responseCode = "200", description = "Successfully retrieved room types")
        @GetMapping("/{partnerId}/room-types")
        public ResponseEntity<List<com.hotello.modules.hotel.dto.response.RoomTypeResponseDTO>> getRoomTypesByPartnerId(
                        @Parameter(description = "Partner/Hotel ID", required = true) @PathVariable Integer partnerId,
                        @Parameter(description = "Number of guests (default: 2)") @RequestParam(required = false) Integer guestCount,
                        @Parameter(description = "Number of nights (default: 1)") @RequestParam(required = false) Integer nights) {
                List<com.hotello.modules.hotel.dto.response.RoomTypeResponseDTO> roomTypes = roomTypeService
                                .getRoomTypesOfPartnerWithPricing(partnerId, guestCount, nights);
                return ResponseEntity.ok(roomTypes);
        }

        @Operation(summary = "Get Images by Partner ID", description = """
                        Gets all images for a specific hotel/partner.
                        Returns image URLs ordered by display order.
                        """)
        @ApiResponse(responseCode = "200", description = "Successfully retrieved images")
        @GetMapping("/{partnerId}/images")
        public ResponseEntity<List<String>> getImagesByPartnerId(
                        @Parameter(description = "Partner/Hotel ID", required = true) @PathVariable Integer partnerId) {
                List<String> imageUrls = partnerService.getPartnerImageUrls(partnerId);
                return ResponseEntity.ok(imageUrls);
        }
}
