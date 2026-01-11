package com.hotello.modules.partner.controller;

import com.hotello.modules.partner.dto.request.PartnerStaffRequest;
import com.hotello.modules.partner.dto.response.PartnerStaffResponse;
import com.hotello.modules.partner.service.PartnerStaffService;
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
import java.util.Map;

/**
 * REST Controller for managing partner staff
 */
@RestController
@RequestMapping("/api/v1/partners/{partnerId}/staff")
@Tag(name = "Partner Staff Management", description = "APIs for managing hotel staff members")
@RequiredArgsConstructor
public class PartnerStaffController {

    private final PartnerStaffService partnerStaffService;

    @Operation(summary = "Get All Staff of a Partner", description = "Retrieves all staff members associated with a partner hotel.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved staff list"),
            @ApiResponse(responseCode = "404", description = "Partner not found")
    })
    @GetMapping
    public ResponseEntity<List<PartnerStaffResponse>> getPartnerStaff(
            @Parameter(description = "ID of the partner", required = true) @PathVariable Integer partnerId) {
        List<PartnerStaffResponse> staff = partnerStaffService.getStaffByPartnerId(partnerId);
        return ResponseEntity.ok(staff);
    }

    @Operation(summary = "Add Staff to Partner", description = """
            Adds a user as staff member to a partner hotel.

            **Business Rules:**
            - User must exist in the system
            - User cannot be added twice to the same partner
            """)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Staff added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Partner or User not found"),
            @ApiResponse(responseCode = "409", description = "User is already staff of this partner")
    })
    @PostMapping
    public ResponseEntity<PartnerStaffResponse> addStaff(
            @Parameter(description = "ID of the partner", required = true) @PathVariable Integer partnerId,
            @Valid @RequestBody PartnerStaffRequest request) {
        PartnerStaffResponse staff = partnerStaffService.addStaff(partnerId, request);
        return new ResponseEntity<>(staff, HttpStatus.CREATED);
    }

    @Operation(summary = "Update Staff Position", description = "Updates the position/role of a staff member at a partner hotel.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Position updated successfully"),
            @ApiResponse(responseCode = "404", description = "Staff relationship not found")
    })
    @PatchMapping("/{userId}")
    public ResponseEntity<PartnerStaffResponse> updateStaffPosition(
            @Parameter(description = "ID of the partner", required = true) @PathVariable Integer partnerId,

            @Parameter(description = "ID of the user/staff", required = true) @PathVariable Integer userId,

            @RequestBody Map<String, String> request) {
        String position = request.get("position");
        PartnerStaffResponse staff = partnerStaffService.updateStaffPosition(partnerId, userId, position);
        return ResponseEntity.ok(staff);
    }

    @Operation(summary = "Remove Staff from Partner", description = "Removes a staff member from a partner hotel.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Staff removed successfully"),
            @ApiResponse(responseCode = "404", description = "Staff relationship not found")
    })
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeStaff(
            @Parameter(description = "ID of the partner", required = true) @PathVariable Integer partnerId,

            @Parameter(description = "ID of the user/staff", required = true) @PathVariable Integer userId) {
        partnerStaffService.removeStaff(partnerId, userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Check if User is Staff", description = "Checks if a user is a staff member of a partner hotel.")
    @ApiResponse(responseCode = "200", description = "Returns true/false")
    @GetMapping("/{userId}/check")
    public ResponseEntity<Map<String, Boolean>> checkIfStaff(
            @Parameter(description = "ID of the partner", required = true) @PathVariable Integer partnerId,

            @Parameter(description = "ID of the user", required = true) @PathVariable Integer userId) {
        boolean isStaff = partnerStaffService.isStaff(partnerId, userId);
        return ResponseEntity.ok(Map.of("isStaff", isStaff));
    }
}
