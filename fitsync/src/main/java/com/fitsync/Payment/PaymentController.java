
package com.fitsync.Payment;

import com.fitsync.common.enums.PaymentStatus;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final ReceiptService receiptService;

    public PaymentController(
            PaymentService paymentService,
            PaymentRepository paymentRepository,
            ReceiptService receiptService) {

        this.paymentService = paymentService;
        this.paymentRepository = paymentRepository;
        this.receiptService = receiptService;
    }

    @PostMapping("/cash")
    public ResponseEntity<PaymentResponseDto> createCashPayment(
            @Valid @RequestBody PaymentRequestDto requestDto) {

        PaymentResponseDto response =
                paymentService.createCashPayment(requestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<PaymentResponseDto>> getMemberPaymentHistory(
            @PathVariable Long memberId) {

        return ResponseEntity.ok(
                paymentService.getMemberPaymentHistory(memberId)
        );
    }

    @GetMapping("/gym/{gymId}")
    public ResponseEntity<List<PaymentResponseDto>> getGymPaymentHistory(
            @PathVariable Long gymId) {

        return ResponseEntity.ok(
                paymentService.getGymPaymentHistory(gymId)
        );
    }

    @GetMapping("/gym/{gymId}/status/{status}")
    public ResponseEntity<List<PaymentResponseDto>> getGymPaymentsByStatus(
            @PathVariable Long gymId,
            @PathVariable PaymentStatus status) {

        return ResponseEntity.ok(
                paymentService.getGymPaymentsByStatus(gymId, status)
        );
    }

    @GetMapping("/{paymentId}/gym/{gymId}")
    public ResponseEntity<PaymentResponseDto> getPaymentById(
            @PathVariable Long paymentId,
            @PathVariable Long gymId) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(paymentId, gymId)
        );
    }

    // Download payment receipt PDF
    @GetMapping("/{paymentId}/receipt")
    public ResponseEntity<byte[]> downloadReceipt(
            @PathVariable Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        if (payment.getStatus() !=
                com.fitsync.common.enums.PaymentStatus.SUCCESS) {
            throw new RuntimeException(
                    "Receipt is available only for successful payments");
        }

        byte[] pdf = receiptService.generateReceipt(payment);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=receipt-" +
                                payment.getReceiptNumber() + ".pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
