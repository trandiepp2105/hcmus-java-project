package com.hotello.modules.partner.repository;

import com.hotello.modules.partner.model.PartnerStaff;
import com.hotello.modules.partner.model.PartnerStaff.PartnerStaffId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for PartnerStaff entity
 */
@Repository
public interface PartnerStaffRepository extends JpaRepository<PartnerStaff, PartnerStaffId> {

    /**
     * Find all staff members of a partner
     */
    List<PartnerStaff> findByPartner_Id(Integer partnerId);

    /**
     * Find all partners that a user is staff of
     */
    List<PartnerStaff> findByUser_Id(Integer userId);

    /**
     * Check if a user is staff of a partner
     */
    boolean existsByPartner_IdAndUser_Id(Integer partnerId, Integer userId);

    /**
     * Delete all staff of a partner
     */
    void deleteByPartner_Id(Integer partnerId);
}
