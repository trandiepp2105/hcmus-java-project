package com.hotello.modules.payment.service.impl;

import com.hotello.modules.payment.dto.request.PaymentRequest;
import com.hotello.modules.payment.dto.response.PaymentResponse;
import com.hotello.modules.payment.model.Payment;
import com.hotello.modules.payment.model.PaymentMethod;
import com.hotello.modules.payment.repository.PaymentRepository;
import com.hotello.modules.payment.repository.PaymentMethodRepository;
import com.hotello.modules.payment.service.PaymentService;
import com.hotello.modules.booking.repository.BookingRepository;
import com.hotello.common.constant.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service implementation for payment management
 * Handles payment records with booking and payment method relationships
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final PaymentMethodRepository paymentMethodRepository;

    /**
     * Helper: Get payment or throw exception
     */
    private Payment getPaymentOrThrow(Integer paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found with ID: " + paymentId));
    }

    /**
     * Helper: Convert entity to DTO
     */
    private PaymentResponse mapToDTO(Payment payment) {
        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .bookingId(payment.getBooking().getId())
                .methodId(payment.getPaymentMethod().getId())
                .methodName(payment.getPaymentMethod().getName())
                .amount(payment.getAmount())
                .paidAt(payment.getPaidAt())
                .status(payment.getStatus())
                .build();
    }

    /**
     * Get all payments with optional filters
     */
    @Override
    public List<PaymentResponse> getAllPayments(PaymentStatus status, com.hotello.common.constant.PaymentMethod method,
            LocalDate date) {
        log.info("Fetching payments with filters - Status: {}, Date: {}", status, date);
        List<Payment> payments;

        // Note: method parameter is ignored since we now use FK relationship
        if (status != null) {
            payments = paymentRepository.findByStatus(status);
        } else if (date != null) {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(23, 59, 59);
            payments = paymentRepository.findByPaidAtBetween(startOfDay, endOfDay);
        } else {
            payments = paymentRepository.findAll();
        }

        return payments.stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Get payment by ID
     */
    @Override
    public PaymentResponse getPaymentById(Integer paymentId) {
        log.info("Fetching payment with ID: {}", paymentId);
        Payment payment = getPaymentOrThrow(paymentId);
        return mapToDTO(payment);
    }

    /**
     * Create new payment
     */
    @Override
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        log.info("Creating payment for booking ID: {}", request.getBookingId());

        Payment payment = new Payment();

        // Set booking relationship
        payment.setBooking(bookingRepository.findById(request.getBookingId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Booking not found with ID: " + request.getBookingId())));

        // Set payment method relationship
        payment.setPaymentMethod(paymentMethodRepository.findById(request.getMethodId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Payment method not found with ID: " + request.getMethodId())));

        payment.setAmount(request.getAmount());
        payment.setPaidAt(request.getPaidAt() != null ? request.getPaidAt() : LocalDateTime.now());
        payment.setStatus(request.getStatus() != null ? request.getStatus() : PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created successfully with ID: {}", savedPayment.getId());
        return mapToDTO(savedPayment);
    }

    /**
     * Update payment
     */
    @Override
    @Transactional
    public PaymentResponse updatePayment(Integer paymentId, PaymentRequest request) {
        log.info("Updating payment with ID: {}", paymentId);
        Payment payment = getPaymentOrThrow(paymentId);

        // Update fields if provided
        if (request.getBookingId() != null) {
            payment.setBooking(bookingRepository.findById(request.getBookingId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Booking not found with ID: " + request.getBookingId())));
        }

        if (request.getMethodId() != null) {
            payment.setPaymentMethod(paymentMethodRepository.findById(request.getMethodId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Payment method not found with ID: " + request.getMethodId())));
        }

        if (request.getAmount() != null)
            payment.setAmount(request.getAmount());
        if (request.getPaidAt() != null)
            payment.setPaidAt(request.getPaidAt());
        if (request.getStatus() != null)
            payment.setStatus(request.getStatus());

        Payment updatedPayment = paymentRepository.save(payment);
        log.info("Payment updated successfully with ID: {}", paymentId);
        return mapToDTO(updatedPayment);
    }

    /**
     * Delete payment
     */
    @Override
    @Transactional
    public void deletePayment(Integer paymentId) {
        log.info("Deleting payment with ID: {}", paymentId);
        if (!paymentRepository.existsById(paymentId)) {
            throw new IllegalArgumentException("Payment not found with ID: " + paymentId);
        }
        paymentRepository.deleteById(paymentId);
        log.info("Payment deleted successfully with ID: {}", paymentId);
    }
}
