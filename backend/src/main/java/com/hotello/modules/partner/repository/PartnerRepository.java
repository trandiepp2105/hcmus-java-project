package com.hotello.modules.partner.repository;

import com.hotello.modules.partner.model.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface PartnerRepository extends JpaRepository<Partner, Integer> {

    // Find partner by contact email.
    Optional<Partner> findByContactEmail(String contactEmail);

    // Find all partners by a specific status (e.g., 'Active')
    List<Partner> findAllByStatus(String status);

    boolean existsByContactEmail(String contactEmail);

    boolean existsByContactPhone(String contactPhone);

    /**
     * Count number of hotels/partners in a specific province
     * Used for displaying hotel count in address search
     */
    long countByProvinceContainingIgnoreCase(String province);

    /**
     * Find partners by province and status (for search functionality)
     */
    List<Partner> findByProvinceContainingIgnoreCaseAndStatus(String province, String status);

    /**
     * Find partners by province, district and status (for more specific search)
     */
    List<Partner> findByProvinceContainingIgnoreCaseAndDistrictContainingIgnoreCaseAndStatus(
            String province, String district, String status);
}
