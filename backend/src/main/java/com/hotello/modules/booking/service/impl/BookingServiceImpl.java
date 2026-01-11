package com.hotello.modules.booking.service.impl;

import com.hotello.modules.booking.dto.request.BookingItemRequest;
import com.hotello.modules.booking.dto.request.BookingRequest;
import com.hotello.modules.booking.dto.request.PriceCalculationRequest;
import com.hotello.modules.booking.dto.response.BookingResponse;
import com.hotello.modules.booking.dto.response.PriceCalculationResponse;
import com.hotello.modules.booking.model.BookingItem;
import com.hotello.modules.booking.repository.BookingItemRepository;
import com.hotello.modules.hotel.repository.RoomTypeRepository;
import com.hotello.modules.hotel.repository.RoomRepository;
import com.hotello.modules.hotel.model.RoomType;
import com.hotello.modules.hotel.model.Room;
import com.hotello.modules.hotel.util.RoomStatus;
import com.hotello.common.exception.ResourceNotFoundException;
import com.hotello.modules.booking.model.Booking;
import com.hotello.modules.booking.repository.BookingRepository;
import com.hotello.modules.booking.service.BookingService;
import com.hotello.modules.user.repository.UserRepository;
import com.hotello.modules.partner.repository.PartnerRepository;

import com.hotello.modules.payment.repository.CouponRepository;
import com.hotello.modules.payment.repository.PaymentRepository;
import com.hotello.modules.payment.repository.PaymentMethodRepository;
import com.hotello.modules.payment.model.Payment;
import com.hotello.modules.payment.model.PaymentMethod;
import com.hotello.common.constant.PaymentStatus;
import com.hotello.common.service.EmailService;
import com.hotello.common.constant.BookingStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.hotello.modules.booking.dto.SpecialRequestsDTO;

/**
 * Service implementation cho quản lý booking
 * Đã refactor theo hotel module pattern:
 * - Thêm @Slf4j cho logging
 * - Thêm helper methods: getBookingOrThrow(), mapToDTO()
 * - Sử dụng IllegalArgumentException thay vì custom exception
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final UserRepository userRepository;
    private final PartnerRepository partnerRepository;
    private final com.hotello.modules.partner.repository.PartnerImageRepository partnerImageRepository;
    private final com.hotello.modules.partner.repository.ReviewRepository reviewRepository;

    private final CouponRepository couponRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final EmailService emailService;

    /**
     * Helper method: Lấy booking từ DB hoặc throw exception nếu không tìm thấy
     * 
     * @param bookingId ID của booking cần tìm
     * @return Booking entity
     * @throws IllegalArgumentException nếu không tìm thấy booking
     */
    private Booking getBookingOrThrow(Integer bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + bookingId));
    }

    /**
     * Helper method: Chuyển đổi Entity sang DTO
     * Sử dụng Builder pattern để tạo BookingResponse
     * 
     * @param booking Entity từ database
     * @return BookingResponse DTO cho client
     */
    private BookingResponse mapToDTO(Booking booking) {
        List<com.hotello.modules.booking.dto.response.BookingItemResponse> items = booking.getItems().stream()
                .map(item -> com.hotello.modules.booking.dto.response.BookingItemResponse.builder()
                        .orderItemId(item.getId())
                        .roomId(item.getRoom() != null ? item.getRoom().getId() : null)
                        .checkIn(item.getCheckIn())
                        .checkOut(item.getCheckOut())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .specialRequests(item.getSpecialRequests())
                        .roomTypeName(item.getRoom() != null && item.getRoom().getRoomType() != null
                                ? item.getRoom().getRoomType().getTypeName()
                                : null)
                        .build())
                .collect(Collectors.toList());

        String partnerImage = "";
        java.util.Optional<com.hotello.modules.partner.model.PartnerImage> primaryImage = partnerImageRepository
                .findPrimaryImageByPartnerId(booking.getPartner().getId());

        if (primaryImage.isPresent()) {
            partnerImage = primaryImage.get().getImageUrl();
        } else {
            // Fallback: try to get the first available image if no primary is set
            List<com.hotello.modules.partner.model.PartnerImage> images = partnerImageRepository
                    .findByPartnerIdOrderByDisplayOrder(booking.getPartner().getId());
            if (!images.isEmpty()) {
                partnerImage = images.get(0).getImageUrl();
            }
        }

        return BookingResponse.builder()
                .bookingId(booking.getId())
                .bookingCode(booking.getBookingCode())
                .userId(booking.getUser().getId())
                .partnerId(booking.getPartner().getId())
                .couponId(booking.getCoupon() != null ? booking.getCoupon().getId() : null)
                .orderDate(booking.getOrderDate())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .guestName(booking.getGuestName())
                .guestPhone(booking.getGuestPhone())
                .guestEmail(booking.getGuestEmail())
                .partnerName(booking.getPartner().getPartnerName())
                .partnerAddress(booking.getPartner().getFullAddress())
                .partnerImage(partnerImage)
                .isReviewed(reviewRepository.existsByBookingId(booking.getId()))
                .items(items)
                .build();
    }

    /**
     * Lấy danh sách tất cả bookings với các filter tùy chọn
     * 
     * @param status Trạng thái booking (Pending, Confirmed, Cancelled, Completed)
     * @param userID ID của user đặt phòng
     * @param date   Ngày đặt phòng
     * @return List các BookingResponse
     */
    @Override
    public List<BookingResponse> getAllBookings(BookingStatus status, Integer userID, LocalDate date) {
        log.info("Fetching bookings with filters - Status: {}, UserID: {}, Date: {}", status, userID, date);
        List<Booking> bookings;

        // Lọc theo điều kiện: ưu tiên kết hợp nhiều filter, sau đó mới filter đơn
        if (status != null && userID != null) {
            bookings = bookingRepository.findByStatusAndUser_Id(status, userID);
        } else if (status != null) {
            bookings = bookingRepository.findByStatus(status);
        } else if (userID != null) {
            bookings = bookingRepository.findByUser_Id(userID);
        } else if (date != null) {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(23, 59, 59);
            bookings = bookingRepository.findByOrderDateBetween(startOfDay, endOfDay);
        } else {
            bookings = bookingRepository.findAll();
        }

        return bookings.stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Lấy thông tin chi tiết của một booking theo ID
     * 
     * @param bookingId ID của booking cần lấy
     * @return BookingResponse chứa đầy đủ thông tin booking
     * @throws IllegalArgumentException nếu không tìm thấy booking
     */
    @Override
    public BookingResponse getBookingById(Integer bookingId) {
        log.info("Fetching booking with ID: {}", bookingId);
        Booking booking = getBookingOrThrow(bookingId);
        return mapToDTO(booking);
    }

    /**
     * Tạo booking mới
     * 
     * @Transactional: Tự động rollback nếu có lỗi
     * @param request BookingRequest chứa thông tin booking
     * @return BookingResponse với thông tin booking vừa tạo (bao gồm ID tự động
     *         sinh)
     */
    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        log.info("Creating booking for user ID: {}", request.getUserId());

        // Tạo entity mới từ request
        Booking booking = new Booking();
        booking.setBookingCode(generateBookingCode());
        // Set relationships from IDs
        booking.setUser(userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + request.getUserId())));
        booking.setPartner(partnerRepository.findById(request.getPartnerId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Partner not found with ID: " + request.getPartnerId())));

        if (request.getCouponId() != null) {
            booking.setCoupon(couponRepository.findById(request.getCouponId())
                    .orElseThrow(
                            () -> new IllegalArgumentException("Coupon not found with ID: " + request.getCouponId())));
        }

        booking.setOrderDate(request.getOrderDate() != null ? request.getOrderDate() : LocalDateTime.now());
        booking.setTotalAmount(request.getTotalAmount());

        // Lấy payment method để xác định status của booking
        PaymentMethod paymentMethod = paymentMethodRepository.findById(request.getPaymentMethodId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Payment method not found with ID: " + request.getPaymentMethodId()));

        // Set booking status dựa trên payment method:
        // CASH = UNPAID (thanh toán tại khách sạn), QR_CODE = PAID (thanh toán online)
        if ("CASH".equals(paymentMethod.getProvider())) {
            booking.setStatus(BookingStatus.UNPAID);
        } else if ("QR_CODE".equals(paymentMethod.getProvider())) {
            booking.setStatus(BookingStatus.PAID);
        } else {
            // Default: UNPAID for other methods
            booking.setStatus(request.getStatus() != null ? request.getStatus() : BookingStatus.UNPAID);
        }

        booking.setGuestName(request.getGuestName());
        booking.setGuestPhone(request.getGuestPhone());
        booking.setGuestEmail(request.getGuestEmail());

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created successfully with ID: {}", savedBooking.getId());

        // Tạo Payment record với status PENDING
        Payment payment = new Payment();
        payment.setBooking(savedBooking);
        payment.setPaymentMethod(paymentMethod);
        payment.setAmount(savedBooking.getTotalAmount());
        payment.setStatus(PaymentStatus.PENDING);
        // paidAt sẽ được set khi payment completed

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment record created with ID: {} for booking: {}", savedPayment.getId(), savedBooking.getId());

        // Create booking items from request
        List<BookingItem> savedItems = new ArrayList<>();
        String roomTypeName = "";
        LocalDate checkInDate = null;
        LocalDate checkOutDate = null;

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (BookingItemRequest itemRequest : request.getItems()) {
                BookingItem bookingItem = new BookingItem();
                bookingItem.setBooking(savedBooking);

                // Find room by ID, or find first available room of room type if not found
                // (Android client sends roomTypeId as roomId)
                Room room = roomRepository.findById(itemRequest.getRoomId()).orElse(null);

                if (room == null) {
                    // Try to find a room from the room type (assuming roomId is actually
                    // roomTypeId)
                    List<Room> availableRooms = roomRepository.findAllByRoomType_IdAndStatus(
                            itemRequest.getRoomId(), RoomStatus.AVAILABLE);
                    if (!availableRooms.isEmpty()) {
                        room = availableRooms.get(0);
                    } else {
                        // Try to get any room of this type
                        RoomType roomType = roomTypeRepository.findById(itemRequest.getRoomId()).orElse(null);
                        if (roomType != null && roomType.getRooms() != null && !roomType.getRooms().isEmpty()) {
                            room = roomType.getRooms().iterator().next();
                        } else {
                            throw new IllegalArgumentException(
                                    "No room found with ID or RoomType ID: " + itemRequest.getRoomId());
                        }
                    }
                }
                bookingItem.setRoom(room);

                // Get room type name for email
                if (room.getRoomType() != null && roomTypeName.isEmpty()) {
                    roomTypeName = room.getRoomType().getTypeName();
                }

                bookingItem.setCheckIn(itemRequest.getCheckIn());
                bookingItem.setCheckOut(itemRequest.getCheckOut());
                bookingItem.setQuantity(itemRequest.getQuantity() != null ? itemRequest.getQuantity() : 1);
                bookingItem.setPrice(itemRequest.getPrice());
                bookingItem.setSpecialRequests(itemRequest.getSpecialRequests());

                // Keep track of dates for email
                if (checkInDate == null || itemRequest.getCheckIn().isBefore(checkInDate)) {
                    checkInDate = itemRequest.getCheckIn();
                }
                if (checkOutDate == null || itemRequest.getCheckOut().isAfter(checkOutDate)) {
                    checkOutDate = itemRequest.getCheckOut();
                }

                BookingItem savedItem = bookingItemRepository.save(bookingItem);
                savedItems.add(savedItem);
                log.info("BookingItem created with ID: {}", savedItem.getId());
            }
        }

        // Update booking with items to prevent NPE in mapToDTO
        savedBooking.setItems(savedItems);

        // Send confirmation email if guest email is provided
        if (savedBooking.getGuestEmail() != null && !savedBooking.getGuestEmail().isEmpty()) {
            try {
                String hotelName = savedBooking.getPartner() != null ? savedBooking.getPartner().getPartnerName() : "";
                String totalPrice = savedBooking.getTotalAmount() != null
                        ? String.format("%,.0f VND", savedBooking.getTotalAmount())
                        : "";

                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                String checkInStr = checkInDate != null ? checkInDate.format(dateFormatter) : "";
                String checkOutStr = checkOutDate != null ? checkOutDate.format(dateFormatter) : "";

                // Get hotel address and phone from partner
                String hotelAddress = "";
                String hotelPhone = "";
                if (savedBooking.getPartner() != null) {
                    // Get full address from partner
                    if (savedBooking.getPartner().getFullAddress() != null
                            && !savedBooking.getPartner().getFullAddress().isEmpty()) {
                        hotelAddress = savedBooking.getPartner().getFullAddress();
                    }

                    // Get phone
                    if (savedBooking.getPartner().getContactPhone() != null) {
                        hotelPhone = savedBooking.getPartner().getContactPhone();
                    }
                }

                // Parse special requests JSON to get custom check-in/out times
                String checkInTime = null;
                String checkOutTime = null;
                if (!savedItems.isEmpty() && savedItems.get(0).getSpecialRequests() != null) {
                    SpecialRequestsDTO specialRequests = parseSpecialRequests(savedItems.get(0).getSpecialRequests());
                    if (specialRequests != null) {
                        checkInTime = specialRequests.getCheckInTime();
                        checkOutTime = specialRequests.getCheckOutTime();
                    }
                }

                emailService.sendBookingConfirmation(
                        savedBooking.getGuestEmail(),
                        savedBooking.getGuestName() != null ? savedBooking.getGuestName() : "Quý khách",
                        savedBooking.getBookingCode(),
                        hotelName,
                        checkInStr,
                        checkOutStr,
                        roomTypeName,
                        totalPrice,
                        hotelAddress,
                        hotelPhone,
                        checkInTime,
                        checkOutTime,
                        savedBooking.getGuestPhone());
                log.info("Confirmation email sent to: {}", savedBooking.getGuestEmail());
            } catch (Exception e) {
                log.error("Failed to send confirmation email to: {}", savedBooking.getGuestEmail(), e);
                // Don't fail the booking if email fails
            }
        }

        return mapToDTO(savedBooking);
    }

    /**
     * Cập nhật thông tin booking
     * Chỉ cập nhật các field không null trong request (partial update)
     * 
     * @param bookingId ID của booking cần update
     * @param request   BookingRequest chứa thông tin mới
     * @return BookingResponse với thông tin đã cập nhật
     */
    @Override
    @Transactional
    public BookingResponse updateBooking(Integer bookingId, BookingRequest request) {
        log.info("Updating booking with ID: {}", bookingId);
        Booking booking = getBookingOrThrow(bookingId);

        // Chỉ update các field không null (partial update pattern)
        if (request.getUserId() != null) {
            booking.setUser(userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + request.getUserId())));
        }
        if (request.getPartnerId() != null) {
            booking.setPartner(partnerRepository.findById(request.getPartnerId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Partner not found with ID: " + request.getPartnerId())));
        }
        if (request.getCouponId() != null) {
            booking.setCoupon(couponRepository.findById(request.getCouponId())
                    .orElseThrow(
                            () -> new IllegalArgumentException("Coupon not found with ID: " + request.getCouponId())));
        }
        if (request.getOrderDate() != null)
            booking.setOrderDate(request.getOrderDate());
        if (request.getTotalAmount() != null)
            booking.setTotalAmount(request.getTotalAmount());
        if (request.getStatus() != null)
            booking.setStatus(request.getStatus());
        if (request.getGuestName() != null)
            booking.setGuestName(request.getGuestName());
        if (request.getGuestPhone() != null)
            booking.setGuestPhone(request.getGuestPhone());
        if (request.getGuestEmail() != null)
            booking.setGuestEmail(request.getGuestEmail());

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Booking updated successfully with ID: {}", bookingId);
        return mapToDTO(updatedBooking);
    }

    /**
     * Xóa booking khỏi hệ thống
     * Validate booking phải tồn tại trước khi xóa
     * 
     * @param bookingId ID của booking cần xóa
     * @throws IllegalArgumentException nếu booking không tồn tại
     */
    @Override
    @Transactional
    public void deleteBooking(Integer bookingId) {
        log.info("Deleting booking with ID: {}", bookingId);
        // Validate: Kiểm tra booking có tồn tại không trước khi xóa
        if (!bookingRepository.existsById(bookingId)) {
            throw new IllegalArgumentException("Booking not found with ID: " + bookingId);
        }
        bookingRepository.deleteById(bookingId);
        log.info("Booking deleted successfully with ID: {}", bookingId);
    }

    @Override
    public PriceCalculationResponse calculatePrice(PriceCalculationRequest request) {
        log.info("Calculating price for request: {}", request);

        if (request.getRoomTypeId() == null) {
            throw new IllegalArgumentException("Room Type ID is required for price calculation");
        }

        RoomType roomType = roomTypeRepository.findById(request.getRoomTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("RoomType", "id", request.getRoomTypeId()));

        // Assuming basePrice in database is per night or per unit as stored
        // If RoomType has a 'basePrice' or 'price', use it.
        // NOTE: based on file inspection previously, RoomType likely has 'price'.
        // I will optimistically check RoomType for price/basePrice.
        // Assuming price is BigDecimal based on line 5 of imports in RoomType.java

        int nights = (request.getNights() != null && request.getNights() > 0) ? request.getNights() : 1;

        long basePrice = 0;
        if (roomType.getPrice() != null) {
            basePrice = roomType.getPrice().longValue() * nights;
        }

        // Calculate tax and fees (10% VAT consistently with RoomAvailabilityService)
        long taxAndFees = (long) (basePrice * 0.10);

        long insurancePrice = 0;
        if (Boolean.TRUE.equals(request.getHasInsurance())) {
            insurancePrice = 43500;
        }

        long refundPrice = 0;
        if (Boolean.TRUE.equals(request.getHasRefund())) {
            refundPrice = 54000;
        }

        long totalPrice = basePrice + taxAndFees + insurancePrice + refundPrice;
        long discount = 0; // Future implementation

        return PriceCalculationResponse.builder()
                .basePrice(basePrice)
                .taxAndFees(taxAndFees)
                .insurancePrice(insurancePrice)
                .refundPrice(refundPrice)
                .discount(discount)
                .totalPrice(totalPrice)
                .build();
    }

    private String generateBookingCode() {
        // Generate random 10 digit string
        long number = (long) (Math.random() * 9_000_000_000L) + 1_000_000_000L;
        return String.valueOf(number);
    }

    /**
     * Parse special requests JSON string to DTO
     * Returns null if JSON is invalid or empty
     */
    private SpecialRequestsDTO parseSpecialRequests(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(json, SpecialRequestsDTO.class);
        } catch (JsonProcessingException e) {
            log.warn("Failed to parse special requests JSON: {}", json, e);
            return null;
        }
    }

    /**
     * Format special requests DTO to human-readable string for email
     */

}
