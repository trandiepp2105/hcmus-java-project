package com.hotello.modules.partner.repository;

import com.hotello.modules.partner.model.PartnerImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PartnerImageRepository extends JpaRepository<PartnerImage, Integer> {

    /**
     * Find primary image for a partner
     */
    @Query("SELECT pi FROM PartnerImage pi WHERE pi.partner.id = :partnerId AND pi.isPrimary = true")
    Optional<PartnerImage> findPrimaryImageByPartnerId(@Param("partnerId") Integer partnerId);

    /**
     * Find all images for a partner ordered by display order
     */
    @Query("SELECT pi FROM PartnerImage pi WHERE pi.partner.id = :partnerId ORDER BY pi.displayOrder ASC")
    java.util.List<PartnerImage> findByPartnerIdOrderByDisplayOrder(@Param("partnerId") Integer partnerId);
}
