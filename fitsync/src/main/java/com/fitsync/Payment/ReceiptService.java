
package com.fitsync.Payment;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Element;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;

@Service
public class ReceiptService {

    public byte[] generateReceipt(Payment payment) {

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        Document document = new Document();

        try {

            PdfWriter.getInstance(document, outputStream);
            document.open();

            // Fonts
            Font titleFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 22
            );

            Font normalFont = FontFactory.getFont(
                    FontFactory.HELVETICA, 12
            );

            Font boldFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 12
            );

            // Gym information
            String gymName = payment.getMembership()
                    .getGym().getGymName();

            String gymLogoUrl = payment.getMembership()
                    .getGym().getLogoUrl();


            // =====================================
            // FIRST BOX: GYM LOGO + GYM NAME
            // =====================================

            PdfPTable gymTable = new PdfPTable(1);

            gymTable.setWidthPercentage(60);
            gymTable.setHorizontalAlignment(
                    Element.ALIGN_CENTER
            );

            PdfPCell gymBox = new PdfPCell();

            gymBox.setBorder(Rectangle.NO_BORDER);
            gymBox.setBorderWidth(2f);
            gymBox.setPadding(12);
            gymBox.setHorizontalAlignment(
                    Element.ALIGN_CENTER
            );

            // Dynamic Gym Logo
            try {

                if (gymLogoUrl != null &&
                        !gymLogoUrl.isBlank()) {

                    Image gymLogo = Image.getInstance(
                            new URL(gymLogoUrl)
                    );

                    gymLogo.scaleToFit(350, 200);

                    gymLogo.setAlignment(
                            Element.ALIGN_CENTER
                    );

                    gymBox.addElement(gymLogo);
                }

            } catch (Exception e) {

                System.out.println(
                        "Gym logo could not be loaded: "
                                + e.getMessage()
                );
            }

            // Gym Name below logo
            Paragraph gymNameParagraph = new Paragraph(
                    gymName,
                    boldFont
            );

            gymNameParagraph.setAlignment(
                    Element.ALIGN_CENTER
            );

            gymBox.addElement(gymNameParagraph);

            gymTable.addCell(gymBox);

            document.add(gymTable);

            document.add(new Paragraph(" "));


            // =====================================
            // PAYMENT RECEIPT TITLE
            // =====================================

            Paragraph title = new Paragraph(
                    "PAYMENT RECEIPT",
                    titleFont
            );

            title.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(title);

            document.add(new Paragraph(" "));


            // =====================================
            // RECEIPT DETAILS
            // =====================================

            document.add(new Paragraph(
                    "Receipt Number: " +
                            payment.getReceiptNumber(),
                    boldFont
            ));

            document.add(new Paragraph(" "));

            document.add(new Paragraph(
                    "Member Name: " +
                            payment.getMembership()
                                    .getMember().getFullName(),
                    normalFont
            ));

//            document.add(new Paragraph(
//                    "Gym Name: " + gymName,
//                    normalFont
//            ));

            document.add(new Paragraph(
                    "Membership Plan: " +
                            payment.getMembership()
                                    .getMembershipPlan().getPlanName(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Amount Paid: Rs. " +
                            payment.getAmount(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Payment Method: " +
                            payment.getPaymentMethod(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Payment Status: " +
                            payment.getStatus(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Payment Date: " +
                            payment.getPaymentDate(),
                    normalFont
            ));

            document.add(new Paragraph(" "));


            // =====================================
            // FOOTER
            // =====================================

            Paragraph footer = new Paragraph(
                    "Thank you for choosing " +
                            gymName + "!",
                    normalFont
            );

            footer.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(footer);

            Paragraph poweredBy = new Paragraph(
                    "Powered by FitSync",
                    boldFont
            );

            poweredBy.setAlignment(
                    Element.ALIGN_CENTER
            );

            document.add(poweredBy);

            document.add(new Paragraph(" "));


            // =====================================
            // LAST BOX: FITSYNC LOGO
            // =====================================

            PdfPTable fitSyncTable = new PdfPTable(1);

            fitSyncTable.setWidthPercentage(85);
            fitSyncTable.setHorizontalAlignment(
                    Element.ALIGN_CENTER
            );

            PdfPCell fitSyncBox = new PdfPCell();

            fitSyncBox.setBorder(Rectangle.CCITT_ENCODEDBYTEALIGN);
            fitSyncBox.setBorderWidth(2f);
            fitSyncBox.setPadding(12);
            fitSyncBox.setHorizontalAlignment(
                    Element.ALIGN_CENTER
            );

            try (InputStream inputStream =
                         getClass().getResourceAsStream(
                                 "/static/images/fitsync.png"
                         )) {

                if (inputStream == null) {

                    throw new RuntimeException(
                            "FitSync logo not found in resources"
                    );
                }

                Image fitSyncLogo = Image.getInstance(
                        inputStream.readAllBytes()
                );

                fitSyncLogo.scaleToFit(400, 250);

                fitSyncLogo.setAlignment(
                        Element.ALIGN_CENTER
                );

                fitSyncBox.addElement(fitSyncLogo);
            }

            fitSyncTable.addCell(fitSyncBox);

            document.add(fitSyncTable);


            // Close PDF
            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {

            if (document.isOpen()) {
                document.close();
            }

            throw new RuntimeException(
                    "Error generating payment receipt",
                    e
            );
        }
    }
}
