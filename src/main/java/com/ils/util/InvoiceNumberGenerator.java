package com.ils.util;

import com.ils.dao.InvoiceDAO;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Generates unique invoice numbers of the form INV-YYYYMMDD-#### */
public class InvoiceNumberGenerator {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public static String generate(InvoiceDAO dao) {
        int seq = 1;
        try { seq = dao.nextSequenceForToday(); } catch (Exception ignored) {}
        return "INV-" + LocalDate.now().format(FMT) + "-" + String.format("%04d", seq);
    }
}
