package com.ils.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment {
    private int id;
    private int customerId;
    private String customerName;
    private BigDecimal amount;
    private LocalDate date;

    public Payment() {}
    public Payment(int customerId, BigDecimal amount, LocalDate date) {
        this.customerId = customerId; this.amount = amount; this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}
