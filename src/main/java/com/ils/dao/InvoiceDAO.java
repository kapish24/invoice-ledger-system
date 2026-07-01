package com.ils.dao;

import com.ils.database.DatabaseConnection;
import com.ils.model.Invoice;
import com.ils.model.InvoiceItem;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO for invoice + invoice_item tables. Uses a transaction to persist the header
 *  and its line items atomically. */
public class InvoiceDAO {

    public int insert(Invoice inv) throws SQLException {
        String insHdr = "INSERT INTO invoice(invoice_number, customer_id, date, total) VALUES (?,?,?,?)";
        String insItm = "INSERT INTO invoice_item(invoice_id, item_name, quantity, price, total) VALUES (?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(insHdr, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, inv.getInvoiceNumber());
                ps.setInt(2, inv.getCustomerId());
                ps.setDate(3, Date.valueOf(inv.getDate()));
                ps.setBigDecimal(4, inv.getTotal());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) inv.setId(keys.getInt(1));
                }
            }
            try (PreparedStatement ps = con.prepareStatement(insItm)) {
                for (InvoiceItem it : inv.getItems()) {
                    it.setInvoiceId(inv.getId());
                    ps.setInt(1, inv.getId());
                    ps.setString(2, it.getItemName());
                    ps.setInt(3, it.getQuantity());
                    ps.setBigDecimal(4, it.getPrice());
                    ps.setBigDecimal(5, it.getTotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();
            return inv.getId();
        }
    }

    /** Search invoices by invoice number OR customer name. */
    public List<Invoice> search(String keyword) throws SQLException {
        String sql = """
                SELECT i.invoice_id, i.invoice_number, i.customer_id, i.date, i.total, c.name AS cname
                FROM invoice i JOIN customer c ON i.customer_id = c.customer_id
                WHERE (? = '' OR i.invoice_number LIKE ? OR c.name LIKE ?)
                ORDER BY i.invoice_id DESC
                """;
        List<Invoice> list = new ArrayList<>();
        String k = keyword == null ? "" : keyword.trim();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, k);
            ps.setString(2, "%" + k + "%");
            ps.setString(3, "%" + k + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapHeader(rs));
            }
        }
        return list;
    }

    public List<Invoice> findAll() throws SQLException { return search(""); }

    public List<Invoice> findByCustomer(int customerId) throws SQLException {
        String sql = """
                SELECT i.invoice_id, i.invoice_number, i.customer_id, i.date, i.total, c.name AS cname
                FROM invoice i JOIN customer c ON i.customer_id = c.customer_id
                WHERE i.customer_id = ? ORDER BY i.date, i.invoice_id
                """;
        List<Invoice> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapHeader(rs));
            }
        }
        return list;
    }

    public List<InvoiceItem> findItems(int invoiceId) throws SQLException {
        String sql = "SELECT * FROM invoice_item WHERE invoice_id=?";
        List<InvoiceItem> items = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InvoiceItem it = new InvoiceItem();
                    it.setId(rs.getInt("item_id"));
                    it.setInvoiceId(rs.getInt("invoice_id"));
                    it.setItemName(rs.getString("item_name"));
                    it.setQuantity(rs.getInt("quantity"));
                    it.setPrice(rs.getBigDecimal("price"));
                    it.setTotal(rs.getBigDecimal("total"));
                    items.add(it);
                }
            }
        }
        return items;
    }

    public int count() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM invoice")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public BigDecimal totalInvoiced() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(total),0) FROM invoice")) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public int nextSequenceForToday() throws SQLException {
        String sql = "SELECT COUNT(*)+1 FROM invoice WHERE date = CURRENT_DATE";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    private Invoice mapHeader(ResultSet rs) throws SQLException {
        Invoice i = new Invoice();
        i.setId(rs.getInt("invoice_id"));
        i.setInvoiceNumber(rs.getString("invoice_number"));
        i.setCustomerId(rs.getInt("customer_id"));
        i.setCustomerName(rs.getString("cname"));
        i.setDate(rs.getDate("date").toLocalDate());
        i.setTotal(rs.getBigDecimal("total"));
        return i;
    }
}
