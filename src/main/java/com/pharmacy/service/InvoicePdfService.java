package com.pharmacy.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.pharmacy.config.AppConfig;
import com.pharmacy.model.Sale;
import com.pharmacy.model.SaleItem;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class InvoicePdfService {

    private final AppConfig appConfig;

    public InvoicePdfService(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    public byte[] generateInvoicePdf(Sale sale) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);

            Paragraph header = new Paragraph("PHARMACARE - TAX INVOICE", titleFont);
            header.setSpacingAfter(8);
            doc.add(header);

            doc.add(new Paragraph("Invoice #: " + sale.getInvoiceNumber(), boldFont));
            doc.add(new Paragraph("Date: " + sale.getSaleDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), normalFont));
            doc.add(new Paragraph("Customer: " + sale.getCustomerName(), normalFont));
            doc.add(new Paragraph("Payment Method: " + sale.getPaymentMethod(), normalFont));
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3.2f, 1.5f, 1.0f, 1.4f, 1.5f});

            for (String col : new String[]{"Medicine", "Batch #", "Qty", "Unit Price", "Total"}) {
                PdfPCell cell = new PdfPCell(new Phrase(col, boldFont));
                cell.setBackgroundColor(new BaseColor(232, 240, 254));
                cell.setPadding(6);
                table.addCell(cell);
            }

            String cur = appConfig.getCurrency();
            for (SaleItem item : sale.getItems()) {
                table.addCell(new Phrase(item.getProduct().getName(), normalFont));
                table.addCell(new Phrase(item.getBatchNumber() != null ? item.getBatchNumber() : "-", normalFont));
                table.addCell(new Phrase(String.valueOf(item.getQuantity()), normalFont));
                table.addCell(new Phrase(cur + item.getUnitPrice(), normalFont));
                table.addCell(new Phrase(cur + item.getTotalPrice(), normalFont));
            }
            doc.add(table);
            doc.add(Chunk.NEWLINE);

            doc.add(new Paragraph("Subtotal: " + cur + sale.getTotalAmount(), normalFont));
            doc.add(new Paragraph("Discount: -" + cur + sale.getDiscount(), normalFont));
            doc.add(new Paragraph("Tax (" + appConfig.getTaxPercentage() + "%): " + cur + sale.getTax(), normalFont));
            doc.add(new Paragraph("Grand Total: " + cur + sale.getGrandTotal(), boldFont));

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF invoice", e);
        }
    }
}
