package com.ils.service;

import com.ils.dao.InvoiceDAO;
import com.ils.dao.PaymentDAO;
import com.ils.model.Invoice;
import com.ils.model.Payment;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Builds a per-customer ledger: invoices (debit) + payments (credit) with running balance. */
public class LedgerService {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    public static class Entry {
        public final LocalDate date;
        public final String type;      // INVOICE or PAYMENT
        public final String reference; // invoice number or "PAY-<id>"
        public final BigDecimal debit;
        public final BigDecimal credit;
        public BigDecimal balance;
        public Entry(LocalDate date, String type, String reference, BigDecimal debit, BigDecimal credit) {
            this.date = date; this.type = type; this.reference = reference;
            this.debit = debit; this.credit = credit;
        }
    }

    /** Ledger for a single customer, chronologically ordered. */
    public List<Entry> ledgerFor(int customerId) throws SQLException {
        List<Entry> entries = new ArrayList<>();
        for (Invoice inv : invoiceDAO.findByCustomer(customerId)) {
            entries.add(new Entry(inv.getDate(), "INVOICE", inv.getInvoiceNumber(),
                    inv.getTotal(), BigDecimal.ZERO));
        }
        for (Payment p : paymentDAO.findByCustomer(customerId)) {
            entries.add(new Entry(p.getDate(), "PAYMENT", "PAY-" + p.getId(),
                    BigDecimal.ZERO, p.getAmount()));
        }
        entries.sort(Comparator.comparing((Entry e) -> e.date)
                .thenComparing(e -> "INVOICE".equals(e.type) ? 0 : 1));

        BigDecimal running = BigDecimal.ZERO;
        for (Entry e : entries) {
            running = running.add(e.debit).subtract(e.credit);
            e.balance = running;
        }
        return entries;
    }

    /** Overall outstanding balance across all customers (invoices − payments). */
    public BigDecimal outstandingBalance() throws SQLException {
        return invoiceDAO.totalInvoiced().subtract(paymentDAO.totalPaid());
    }
}
