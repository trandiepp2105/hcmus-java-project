package com.hotello.modules.hotel.service;

import com.hotello.modules.hotel.model.RoomType;
import com.hotello.modules.hotel.repository.RoomTypeRepository;
import com.hotello.modules.partner.model.Partner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Service for calculating room availability and pricing
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoomAvailabilityService {

    private final RoomTypeRepository roomTypeRepository;

    // Tax rate: 10% VAT
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");

    /**
     * Find cheapest available room type that can accommodate guest count
     * 
     * @param partner    The hotel/partner
     * @param guestCount Number of guests
     * @return RoomType or null if no suitable room found
     */
    public RoomType findCheapestAvailableRoomType(Partner partner, int guestCount) {
        // Get all room types for this partner, ordered by price
        List<RoomType> roomTypes = roomTypeRepository.findByPartner_Id(partner.getId());

        // Sort by price ascending
        roomTypes.sort((a, b) -> a.getPrice().compareTo(b.getPrice()));

        log.debug("Checking {} room types for partner {} with {} guests",
                roomTypes.size(), partner.getId(), guestCount);

        for (RoomType roomType : roomTypes) {
            // Check if this room type has available rooms
            long availableCount = roomTypeRepository.countAvailableRoomsInType(roomType.getId());

            if (availableCount == 0) {
                log.debug("RoomType {} has no available rooms, skipping", roomType.getTypeName());
                continue;
            }

            // Calculate how many rooms needed
            int roomsNeeded = calculateRoomsNeeded(roomType, guestCount);

            // Check if we have enough rooms
            if (availableCount >= roomsNeeded) {
                log.info("Found suitable room type: {} (price: {}, rooms needed: {}, available: {})",
                        roomType.getTypeName(), roomType.getPrice(), roomsNeeded, availableCount);
                return roomType;
            } else {
                log.debug("RoomType {} needs {} rooms but only {} available",
                        roomType.getTypeName(), roomsNeeded, availableCount);
            }
        }

        log.warn("No suitable room type found for partner {} with {} guests", partner.getId(), guestCount);
        return null;
    }

    /**
     * Calculate how many rooms needed based on max capacity
     * 
     * @param roomType   The room type
     * @param guestCount Number of guests
     * @return Number of rooms needed
     */
    public int calculateRoomsNeeded(RoomType roomType, int guestCount) {
        int maxCapacity = roomType.getMaxCapacity();

        // Ceiling division: (guestCount + maxCapacity - 1) / maxCapacity
        int roomsNeeded = (guestCount + maxCapacity - 1) / maxCapacity;

        log.debug("Guests: {}, Max capacity: {}, Rooms needed: {}",
                guestCount, maxCapacity, roomsNeeded);

        return roomsNeeded;
    }

    /**
     * Calculate total price with tax
     * 
     * @param discountedPrice Price per room (already discounted)
     * @param roomsNeeded     Number of rooms
     * @param nights          Number of nights
     * @return Total price including tax
     */
    public BigDecimal calculateTotalPriceWithTax(BigDecimal discountedPrice, int roomsNeeded, int nights) {
        // Total = (price per room * rooms needed * nights) * (1 + tax rate)
        BigDecimal subtotal = discountedPrice.multiply(new BigDecimal(roomsNeeded)).multiply(new BigDecimal(nights));
        BigDecimal total = subtotal.multiply(BigDecimal.ONE.add(TAX_RATE));

        // Round to 2 decimal places
        total = total.setScale(2, RoundingMode.HALF_UP);

        log.debug("Price: {}, Rooms: {}, Nights: {}, Subtotal: {}, Tax: {}%, Total: {}",
                discountedPrice, roomsNeeded, nights, subtotal, TAX_RATE.multiply(new BigDecimal("100")), total);

        return total;
    }

    /**
     * Get available room count for a room type
     * 
     * @param roomType The room type
     * @return Number of available rooms
     */
    public long getAvailableRoomCount(RoomType roomType) {
        return roomTypeRepository.countAvailableRoomsInType(roomType.getId());
    }
}
