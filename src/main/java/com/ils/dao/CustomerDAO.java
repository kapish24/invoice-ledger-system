package com.ils.dao;

import com.ils.database.DatabaseConnection;
import com.ils.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Data-access layer for the customer table. */
public class CustomerDAO {

    public int insert(Customer c) throws SQLException {
        String sql = "INSERT INTO customer(name, phone, address) VALUES (?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getAddress());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) { c.setId(keys.getInt(1)); return c.getId(); }
            }
        }
        return -1;
    }

    public void update(Customer c) throws SQLException {
        String sql = "UPDATE customer SET name=?, phone=?, address=? WHERE customer_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getAddress());
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM customer WHERE customer_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Customer findById(int id) throws SQLException {
        String sql = "SELECT * FROM customer WHERE customer_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    /** List all or filter by name/phone containing keyword. */
    public List<Customer> search(String keyword) throws SQLException {
        String sql = (keyword == null || keyword.isBlank())
                ? "SELECT * FROM customer ORDER BY customer_id"
                : "SELECT * FROM customer WHERE name LIKE ? OR phone LIKE ? ORDER BY customer_id";
        List<Customer> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (keyword != null && !keyword.isBlank()) {
                String k = "%" + keyword + "%";
                ps.setString(1, k);
                ps.setString(2, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Customer> findAll() throws SQLException { return search(null); }

    public int count() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM customer")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("customer_id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("address"));
    }
}
