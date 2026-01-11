package com.hotello.modules.partner.service;

import com.hotello.modules.partner.dto.request.PartnerStaffRequest;
import com.hotello.modules.partner.dto.response.PartnerStaffResponse;
import com.hotello.modules.partner.model.Partner;
import com.hotello.modules.partner.model.PartnerStaff;
import com.hotello.modules.partner.model.PartnerStaff.PartnerStaffId;
import com.hotello.modules.partner.repository.PartnerRepository;
import com.hotello.modules.partner.repository.PartnerStaffRepository;
import com.hotello.modules.user.model.User;
import com.hotello.modules.user.repository.UserRepository;
import com.hotello.common.exception.ResourceNotFoundException;
import com.hotello.common.exception.DuplicateResourceException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing partner staff relationships
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PartnerStaffService {

    private final PartnerStaffRepository partnerStaffRepository;
    private final PartnerRepository partnerRepository;
    private final UserRepository userRepository;

    /**
     * Get all staff members of a partner
     */
    @Transactional(readOnly = true)
    public List<PartnerStaffResponse> getStaffByPartnerId(Integer partnerId) {
        log.info("Fetching staff for partner ID: {}", partnerId);

        // Verify partner exists
        if (!partnerRepository.existsById(partnerId)) {
            throw new ResourceNotFoundException("Partner", "ID", partnerId);
        }

        return partnerStaffRepository.findByPartner_Id(partnerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all partners that a user works for
     */
    @Transactional(readOnly = true)
    public List<PartnerStaffResponse> getPartnersByUserId(Integer userId) {
        log.info("Fetching partners for user ID: {}", userId);

        // Verify user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "ID", userId);
        }

        return partnerStaffRepository.findByUser_Id(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Add a staff member to a partner
     */
    @Transactional
    public PartnerStaffResponse addStaff(Integer partnerId, PartnerStaffRequest request) {
        log.info("Adding user {} as staff to partner {}", request.getUserId(), partnerId);

        // Verify partner exists
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Partner", "ID", partnerId));

        // Verify user exists
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "ID", request.getUserId()));

        // Check if already staff
        if (partnerStaffRepository.existsByPartner_IdAndUser_Id(partnerId, request.getUserId())) {
            throw new DuplicateResourceException("PartnerStaff", "user", request.getUserId().toString());
        }

        // Create new staff relationship
        PartnerStaff staff = new PartnerStaff();
        staff.setId(new PartnerStaffId(partnerId, request.getUserId()));
        staff.setPartner(partner);
        staff.setUser(user);
        staff.setPosition(request.getPosition());
        staff.setJoinedAt(LocalDate.now());

        PartnerStaff savedStaff = partnerStaffRepository.save(staff);
        log.info("Successfully added user {} as staff to partner {}", request.getUserId(), partnerId);

        return mapToResponse(savedStaff);
    }

    /**
     * Update staff position
     */
    @Transactional
    public PartnerStaffResponse updateStaffPosition(Integer partnerId, Integer userId, String position) {
        log.info("Updating position for user {} at partner {}", userId, partnerId);

        PartnerStaffId id = new PartnerStaffId(partnerId, userId);
        PartnerStaff staff = partnerStaffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PartnerStaff", "partner_id/user_id",
                        partnerId + "/" + userId));

        staff.setPosition(position);
        PartnerStaff savedStaff = partnerStaffRepository.save(staff);

        log.info("Successfully updated position for user {} at partner {}", userId, partnerId);
        return mapToResponse(savedStaff);
    }

    /**
     * Remove a staff member from a partner
     */
    @Transactional
    public void removeStaff(Integer partnerId, Integer userId) {
        log.info("Removing user {} from partner {} staff", userId, partnerId);

        PartnerStaffId id = new PartnerStaffId(partnerId, userId);

        if (!partnerStaffRepository.existsById(id)) {
            throw new ResourceNotFoundException("PartnerStaff", "partner_id/user_id",
                    partnerId + "/" + userId);
        }

        partnerStaffRepository.deleteById(id);
        log.info("Successfully removed user {} from partner {} staff", userId, partnerId);
    }

    /**
     * Check if a user is staff of a partner
     */
    @Transactional(readOnly = true)
    public boolean isStaff(Integer partnerId, Integer userId) {
        return partnerStaffRepository.existsByPartner_IdAndUser_Id(partnerId, userId);
    }

    // ==================== Private Helper Methods ====================

    private PartnerStaffResponse mapToResponse(PartnerStaff staff) {
        return PartnerStaffResponse.builder()
                .partnerId(staff.getPartner().getId())
                .partnerName(staff.getPartner().getPartnerName())
                .userId(staff.getUser().getId())
                .userEmail(staff.getUser().getEmail())
                .userFullName(staff.getUser().getName())
                .position(staff.getPosition())
                .joinedAt(staff.getJoinedAt())
                .build();
    }
}
