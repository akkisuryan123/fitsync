
package com.fitsync.Payment;

import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    private final ReceiptService receiptService;

    @Value("${spring.mail.username}")
    private String senderEmail;


    public EmailService(
            JavaMailSender mailSender,
            ReceiptService receiptService) {

        this.mailSender = mailSender;
        this.receiptService = receiptService;
    }


    public void sendPaymentConfirmation(
            String receiverEmail,
            String memberName,
            Payment payment) {

        try {

            // Gym information
            String gymName = payment.getMembership()
                    .getGym().getGymName();


            // Generate PDF receipt
            byte[] pdfReceipt =
                    receiptService.generateReceipt(payment);


            // Create email
            MimeMessage message =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            message,
                            true,
                            "UTF-8"
                    );


            // Sender name will be gym name
            helper.setFrom(senderEmail, gymName);


            // Receiver
            helper.setTo(receiverEmail);


            // Subject
            helper.setSubject(
                    gymName +
                            " - Payment Confirmation & Receipt"
            );


            // Email body
            String emailBody =

                    "Hello " + memberName + ",\n\n" +

                            "Your membership payment at " +
                            gymName +
                            " has been received successfully.\n\n" +

                            "PAYMENT DETAILS\n" +
                            "------------------------------\n" +

                            "Receipt Number: " +
                            payment.getReceiptNumber() + "\n" +

                            "Gym Name: " +
                            gymName + "\n" +

                            "Amount Paid: Rs. " +
                            payment.getAmount() + "\n" +

                            "Payment Method: " +
                            payment.getPaymentMethod() + "\n" +

                            "Payment Status: " +
                            payment.getStatus() + "\n" +

                            "Payment Date: " +
                            payment.getPaymentDate() + "\n\n" +

                            "Please find your payment receipt attached as a PDF.\n\n" +

                            "Thank you for choosing " +
                            gymName + "!\n\n" +

                            "Regards,\n" +
                            gymName + " Team\n\n" +

                            "Powered by FitSync";


            helper.setText(emailBody);


            // Attach PDF receipt
            helper.addAttachment(
                    "Receipt-" +
                            payment.getReceiptNumber() +
                            ".pdf",

                    new ByteArrayResource(pdfReceipt)
            );


            // Send email
            mailSender.send(message);


        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to send payment receipt email",
                    e
            );
        }
    }
}
