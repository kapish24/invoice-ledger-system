package com.ils.util;

import com.ils.model.Customer;
import com.ils.model.Invoice;
import com.ils.model.InvoiceItem;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.File;
import java.time.format.DateTimeFormatter;

/** Renders a professional single-page invoice PDF. */
public class PDFGenerator {

    private static final String COMPANY_NAME = "ILS Enterprises Pvt. Ltd.";
    private static final String COMPANY_ADDR = "Delhi, India · contact@ils.example · +91-99999-99999";

    /**
     * Writes {@code invoice} as a PDF to {@code outputFile}.
     * @return the file that was written.
     */
    public static File generate(Invoice invoice, Customer customer, File outputFile) throws Exception {
        try (PdfWriter writer = new PdfWriter(outputFile);
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf)) {

            doc.add(new Paragraph(COMPANY_NAME)
                    .setBold().setFontSize(20).setFontColor(ColorConstants.DARK_GRAY));
            doc.add(new Paragraph(COMPANY_ADDR).setFontSize(10).setFontColor(ColorConstants.GRAY));
            doc.add(new Paragraph("TAX INVOICE").setBold().setFontSize(14)
                    .setTextAlignment(TextAlignment.RIGHT));

            Table meta = new Table(UnitValue.createPercentArray(new float[]{1,1}))
                    .useAllAvailableWidth().setMarginTop(10);
            meta.addCell(cell("Bill To:\n" + customer.getName()
                    + "\n" + safe(customer.getAddress())
                    + "\nPhone: " + safe(customer.getPhone())));
            meta.addCell(cell("Invoice #: " + invoice.getInvoiceNumber()
                    + "\nDate: " + invoice.getDate().format(DateTimeFormatter.ISO_DATE)
                    + "\nCustomer ID: " + customer.getId())
                    .setTextAlignment(TextAlignment.RIGHT));
            doc.add(meta);

            Table t = new Table(UnitValue.createPercentArray(new float[]{1,5,2,2,2}))
                    .useAllAvailableWidth().setMarginTop(15);
            String[] headers = {"#", "Item", "Qty", "Price", "Total"};
            for (String h : headers) {
                t.addHeaderCell(new Cell().add(new Paragraph(h).setBold())
                        .setBackgroundColor(ColorConstants.LIGHT_GRAY));
            }
            int i = 1;
            for (InvoiceItem it : invoice.getItems()) {
                t.addCell(String.valueOf(i++));
                t.addCell(it.getItemName());
                t.addCell(String.valueOf(it.getQuantity()));
                t.addCell(it.getPrice().toPlainString());
                t.addCell(it.getTotal().toPlainString());
            }
            doc.add(t);

            doc.add(new Paragraph("Grand Total: " + invoice.getTotal().toPlainString())
                    .setBold().setFontSize(13).setTextAlignment(TextAlignment.RIGHT).setMarginTop(10));

            doc.add(new Paragraph("Thank you for your business!")
                    .setItalic().setFontColor(ColorConstants.GRAY).setMarginTop(30)
                    .setTextAlignment(TextAlignment.CENTER));
        }
        return outputFile;
    }

    private static Cell cell(String text) {
        return new Cell().add(new Paragraph(text)).setBorder(Border.NO_BORDER);
    }
    private static String safe(String s) { return s == null ? "" : s; }
}
