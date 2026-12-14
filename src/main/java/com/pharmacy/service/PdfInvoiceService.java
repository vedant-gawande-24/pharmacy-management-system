package com.pharmacy.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.pharmacy.model.Sale;
import com.pharmacy.model.SaleItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;

@Service
public class PdfInvoiceService {

    @Value("${app.pharmacy.name:PHARMACARE Central Pharmacy}")
    private String pharmacyName;

    @Value("${app.pharmacy.currency:$}")
    private String currency;

    public byte[] generateInvoicePdf(Sale sale) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
            Font regularFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);

            Paragraph header = new Paragraph(pharmacyName + " — TAX INVOICE", titleFont);
            header.setAlignment(Element.ALIGN_CENTER);
            header.setSpacingAfter(12f);
            doc.add(header);

            doc.add(new Paragraph("Invoice No: " + sale.getInvoiceNumber(), boldFont));
            doc.add(new Paragraph("Customer: " + sale.getCustomerName(), regularFont));
            doc.add(new Paragraph("Date: " + sale.getSaleDate().toString().replace("T", " "), regularFont));
            doc.add(new Paragraph("Payment Method: " + sale.getPaymentMethod(), regularFont));
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3.2f, 1.5f, 1.0f, 1.3f, 1.5f});

            for (String col : new String[]{"Medicine", "Batch", "Qty", "Unit Price", "Total"}) {
                PdfPCell cell = new PdfPCell(new Phrase(col, boldFont));
                cell.setBackgroundColor(new BaseColor(240, 244, 248));
                cell.setPadding(6f);
                table.addCell(cell);
            }

            for (SaleItem item : sale.getItems()) {
                table.addCell(new Phrase(item.getProduct().getName(), regularFont));
                table.addCell(new Phrase(item.getBatchNumber() != null ? item.getBatchNumber() : "-", regularFont));
                table.addCell(new Phrase(String.valueOf(item.getQuantity()), regularFont));
                table.addCell(new Phrase(currency + item.getUnitPrice(), regularFont));
                table.addCell(new Phrase(currency + item.getTotalPrice(), regularFont));
            }
            doc.add(table);
            doc.add(Chunk.NEWLINE);

            doc.add(new Paragraph("Subtotal: " + currency + sale.getTotalAmount(), regularFont));
            doc.add(new Paragraph("Discount: -" + currency + sale.getDiscount(), regularFont));
            doc.add(new Paragraph("Tax: " + currency + sale.getTax(), regularFont));
            doc.add(new Paragraph("Grand Total: " + currency + sale.getGrandTotal(), titleFont));

            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF invoice", e);
        }
    }
}
