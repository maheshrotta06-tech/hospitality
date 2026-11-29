package com.hotel.payment.service;

import com.hotel.payment.client.BookingServiceClient;
import com.hotel.payment.dto.PaymentRequest;
import com.hotel.payment.dto.PaymentResponse;
import com.hotel.payment.entity.Payment;
import com.hotel.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingServiceClient bookingServiceClient;

    public PaymentService(PaymentRepository paymentRepository, BookingServiceClient bookingServiceClient) {
        this.paymentRepository = paymentRepository;
        this.bookingServiceClient = bookingServiceClient;
    }

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        // 1. Idempotency Check: Prevent duplicate payment processing with the same key
        if (paymentRepository.existsByIdempotencyKey(request.getIdempotencyKey())) {
            throw new IllegalStateException("Duplicate Payment: Transaction with idempotency key '" +
                    request.getIdempotencyKey() + "' has already been executed");
        }

        // 2. Booking Paid Check: Prevent double payments for the same booking ID
        if (paymentRepository.existsByBookingIdAndPaymentStatus(request.getBookingId(), "SUCCESS")) {
            throw new IllegalStateException("Duplicate Payment: Booking ID " +
                    request.getBookingId() + " has already been paid for");
        }

        // 3. Process payment transaction
        String paymentRef = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Payment payment = new Payment(
                paymentRef,
                request.getBookingId(),
                request.getAmount(),
                request.getPaymentMethod().toUpperCase(),
                "SUCCESS",
                request.getIdempotencyKey()
        );

        Payment saved = paymentRepository.save(payment);

        // 4. Feign RPC call to Booking Service to transition booking status to CONFIRMED
        try {
            bookingServiceClient.confirmBooking(request.getBookingId());
        } catch (Exception e) {
            // In a production saga, compensatory rollback would be triggered here
        }

        return mapToResponse(saved, "Payment processed successfully");
    }

    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Payment not found with ID: " + id));
        return mapToResponse(payment, "Payment retrieved successfully");
    }

    public PaymentResponse getPaymentByBookingId(Long bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Payment not found for booking ID: " + bookingId));
        return mapToResponse(payment, "Payment retrieved successfully");
    }

    public PaymentResponse getPaymentByReference(String reference) {
        Payment payment = paymentRepository.findByPaymentReference(reference)
                .orElseThrow(() -> new NoSuchElementException("Payment not found with reference: " + reference));
        return mapToResponse(payment, "Payment retrieved successfully");
    }

    private PaymentResponse mapToResponse(Payment p, String message) {
        return new PaymentResponse(
                p.getId(),
                p.getPaymentReference(),
                p.getBookingId(),
                p.getAmount(),
                p.getPaymentMethod(),
                p.getPaymentStatus(),
                p.getIdempotencyKey(),
                p.getTransactionDate(),
                message
        );
    }
}
