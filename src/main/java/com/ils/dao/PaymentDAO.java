package com.ils.dao;

import com.ils.database.DatabaseConnection;
import com.ils.model.Payment;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    public int insert(Payment p) throws SQLException {
        String sql = "INSERT INTO payment(customer_id, amount, date) VALUES (?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getCustomerId());
            ps.setBigDecimal(2, p.getAmount());
            ps.setDate(3, Date.valueOf(p.getDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) { p.setId(keys.getInt(1)); return p.getId(); }
            }
        }
        return -1;
    }

    public List<Payment> findAll() throws SQLException {
        String sql = """
                SELECT p.*, c.name AS cname FROM payment p
                JOIN customer c ON p.customer_id = c.customer_id
                ORDER BY p.payment_id DESC""";
        List<Payment> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Payment> findByCustomer(int customerId) throws SQLException {
        String sql = """
                SELECT p.*, c.name AS cname FROM payment p
                JOIN customer c ON p.customer_id = c.customer_id
                WHERE p.customer_id=? ORDER BY p.date, p.payment_id""";
        List<Payment> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int count() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM payment")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public BigDecimal totalPaid() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(amount),0) FROM payment")) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    private Payment map(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("payment_id"));
        p.setCustomerId(rs.getInt("customer_id"));
        p.setCustomerName(rs.getString("cname"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setDate(rs.getDate("date").toLocalDate());
        return p;
    }
}
