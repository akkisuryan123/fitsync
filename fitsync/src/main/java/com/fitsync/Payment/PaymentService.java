
package com.fitsync.Payment;

import com.fitsync.Member.Membership;
import com.fitsync.Member.MembershipRepository;
import com.fitsync.common.enums.PaymentMethod;
import com.fitsync.common.enums.PaymentStatus;
import com.fitsync.common.enums.MembershipStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final MembershipRepository membershipRepository;
    private final ReceiptNumberService receiptNumberService;

    public PaymentService(
            PaymentRepository paymentRepository,
            MembershipRepository membershipRepository,
            ReceiptNumberService receiptNumberService) {

        this.paymentRepository = paymentRepository;
        this.membershipRepository = membershipRepository;
        this.receiptNumberService = receiptNumberService;
    }

    @Transactional
    public PaymentResponseDto createCashPayment(
            PaymentRequestDto requestDto) {

        // 1. Find membership
        Membership membership = membershipRepository
                .findById(requestDto.getMembershipId())
                .orElseThrow(() ->
                        new RuntimeException("Membership not found"));

        // 2. Validate payment method
        if (requestDto.getPaymentMethod() != PaymentMethod.CASH) {
            throw new RuntimeException("Invalid payment method");
        }

        // 3. Validate membership status
        if (membership.getStatus() != MembershipStatus.PENDING) {
            throw new RuntimeException("Membership is not pending");
        }

        // 4. Validate payment amount
        BigDecimal expectedAmount =
                membership.getMembershipPlan().getPrice();

        if (requestDto.getAmount() == null ||
                requestDto.getAmount().compareTo(expectedAmount) != 0) {

            throw new RuntimeException("Incorrect payment amount");
        }

        // 5. Create payment
        Payment payment = new Payment();

        payment.setMembership(membership);
        payment.setAmount(expectedAmount);
        payment.setPaymentMethod(PaymentMethod.CASH);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaymentDate(LocalDateTime.now());


        // 6. Generate receipt number
        String receiptNumber =
                receiptNumberService.generateReceiptNumber(
                        membership.getGym().getId()
                );

        payment.setReceiptNumber(receiptNumber);

        // 7. Activate membership
        membership.setStatus(MembershipStatus.ACTIVE);

        // 8. Save payment
        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponse(savedPayment);
    }

    private PaymentResponseDto mapToResponse(Payment payment) {

        PaymentResponseDto response = new PaymentResponseDto();

        response.setId(payment.getId());
        response.setMembershipId(
                payment.getMembership().getId());

        response.setMemberName(
                payment.getMembership().getMember().getFullName());

        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setStatus(payment.getStatus());
        response.setTransactionReference(
                payment.getTransactionReference());
        response.setReceiptNumber(payment.getReceiptNumber());

        response.setPaymentDate(payment.getPaymentDate());
        response.setCreatedAt(payment.getCreatedAt());

        return response;
    }

    public List<PaymentResponseDto> getMemberPaymentHistory(
            Long memberId) {

        return paymentRepository.findByMembershipMemberId(memberId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<PaymentResponseDto> getGymPaymentHistory(
            Long gymId) {

        return paymentRepository.findByMembershipGymId(gymId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<PaymentResponseDto> getGymPaymentsByStatus(
            Long gymId,
            PaymentStatus status) {

        return paymentRepository
                .findByMembershipGymIdAndStatus(gymId, status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PaymentResponseDto getPaymentById(
            Long paymentId,
            Long gymId) {

        Payment payment = paymentRepository
                .findByIdAndMembershipGymId(paymentId, gymId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        return mapToResponse(payment);
    }
}
