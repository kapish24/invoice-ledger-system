package com.ils.service;

import com.ils.dao.InvoiceDAO;
import com.ils.model.Invoice;
import com.ils.model.InvoiceItem;
import com.ils.util.InvoiceNumberGenerator;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Business layer for invoices. */
public class InvoiceService {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    /** Builds and persists an invoice. Returns the saved invoice (with id + number). */
    public Invoice createInvoice(int customerId, List<InvoiceItem> items) throws SQLException {
        if (items == null || items.isEmpty())
            throw new IllegalArgumentException("Invoice must contain at least one item");
        Invoice inv = new Invoice();
        inv.setCustomerId(customerId);
        inv.setDate(LocalDate.now());
        inv.setInvoiceNumber(InvoiceNumberGenerator.generate(invoiceDAO));
        inv.setItems(items);
        inv.recalcTotal();
        invoiceDAO.insert(inv);
        return inv;
    }

    public List<Invoice> search(String keyword) throws SQLException {
        return invoiceDAO.search(keyword);
    }

    public List<InvoiceItem> loadItems(int invoiceId) throws SQLException {
        return invoiceDAO.findItems(invoiceId);
    }
}
