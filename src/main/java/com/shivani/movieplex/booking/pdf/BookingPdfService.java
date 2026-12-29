
package com.shivani.movieplex.booking.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.shivani.movieplex.booking.schema.Booking;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class BookingPdfService {

    public byte[] generateTicket(Booking booking) {

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        Document document = new Document();

        try {

            PdfWriter.getInstance(document, outputStream);

            document.open();

            document.add(new Paragraph("MOVIPLEX"));
            document.add(new Paragraph("MOVIE BOOKING TICKET"));
            document.add(new Paragraph(" "));

            document.add(new Paragraph(
                    "Booking Reference: "
                            + booking.getBookingReference()
            ));

            document.add(new Paragraph(
                    "Customer Name: "
                            + booking.getCustomerName()
            ));

            document.add(new Paragraph(
                    "Movie: "
                            + booking.getShowTime().getMovie().getTitle()
            ));

            document.add(new Paragraph(
                    "Cinema: "
                            + booking.getShowTime()
                            .getScreen().getCinema().getName()
            ));

            document.add(new Paragraph(
                    "Screen: "
                            + booking.getShowTime().getScreen().getName()
            ));

            document.add(new Paragraph(
                    "Show Date: "
                            + booking.getShowTime().getShowDate()
            ));

            document.add(new Paragraph(
                    "Show Time: "
                            + booking.getShowTime().getStartTime()
            ));

            document.add(new Paragraph(
                    "Total Seats: "
                            + booking.getTotalSeats()
            ));

            document.add(new Paragraph(
                    "Total Amount: ₹"
                            + booking.getTotalAmount()
            ));

            document.add(new Paragraph(
                    "Booking Status: "
                            + booking.getStatus()
            ));

            document.close();

            return outputStream.toByteArray();

        } catch (DocumentException e) {

            throw new RuntimeException(
                    "Failed to generate booking ticket PDF", e
            );
        }
    }
}
