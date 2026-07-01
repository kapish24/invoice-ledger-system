package com.ils.ui;

import com.ils.dao.CustomerDAO;
import com.ils.dao.PaymentDAO;
import com.ils.model.Customer;
import com.ils.model.Payment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Record customer payments and list recent ones. */
public class PaymentFrame extends JFrame {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final DashboardFrame parent;

    private final JComboBox<Customer> customerCombo = new JComboBox<>();
    private final JTextField amountField = new JTextField(10);
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Customer", "Amount", "Date"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public PaymentFrame(DashboardFrame parent) {
        this.parent = parent;
        setTitle("Payments");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720, 460);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Record Payment"));
        form.add(new JLabel("Customer:")); form.add(customerCombo);
        form.add(new JLabel("Amount:"));   form.add(amountField);
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(dateField);
        JButton save = new JButton("Save");
        form.add(save);
        add(form, BorderLayout.NORTH);

        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        save.addActionListener(e -> save());
        loadCustomers();
        reload();
    }

    private void loadCustomers() {
        try {
            customerCombo.removeAllItems();
            for (Customer c : customerDAO.findAll()) customerCombo.addItem(c);
        } catch (Exception e) { error(e); }
    }

    private void reload() {
        try {
            model.setRowCount(0);
            for (Payment p : paymentDAO.findAll())
                model.addRow(new Object[]{p.getId(), p.getCustomerName(),
                        p.getAmount(), p.getDate()});
        } catch (Exception e) { error(e); }
    }

    private void save() {
        Customer c = (Customer) customerCombo.getSelectedItem();
        if (c == null) { info("Select a customer."); return; }
        BigDecimal amount;
        LocalDate date;
        try { amount = new BigDecimal(amountField.getText().trim()); }
        catch (NumberFormatException e) { info("Amount must be numeric."); return; }
        if (amount.signum() <= 0) { info("Amount must be > 0."); return; }
        try { date = LocalDate.parse(dateField.getText().trim()); }
        catch (Exception e) { info("Date must be YYYY-MM-DD."); return; }

        try {
            paymentDAO.insert(new Payment(c.getId(), amount, date));
            amountField.setText("");
            reload();
            parent.refresh();
        } catch (Exception e) { error(e); }
    }

    private void info(String m) { JOptionPane.showMessageDialog(this, m); }
    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
