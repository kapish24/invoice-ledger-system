package com.ils.ui;

import com.ils.dao.CustomerDAO;
import com.ils.model.Customer;
import com.ils.service.LedgerService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

/** Per-customer ledger with running balance. */
public class LedgerFrame extends JFrame {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final LedgerService ledgerService = new LedgerService();

    private final JComboBox<Customer> customerCombo = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Date", "Type", "Reference", "Debit", "Credit", "Balance"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JLabel balanceLabel = new JLabel("Balance: 0.00");

    public LedgerFrame(DashboardFrame parent) {
        setTitle("Customer Ledger");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Customer:")); top.add(customerCombo);
        JButton load = new JButton("Load Ledger");
        top.add(load);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        balanceLabel.setFont(balanceLabel.getFont().deriveFont(Font.BOLD, 14f));
        balanceLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(balanceLabel, BorderLayout.SOUTH);

        load.addActionListener(e -> load());
        loadCustomers();
    }

    private void loadCustomers() {
        try {
            customerCombo.removeAllItems();
            for (Customer c : customerDAO.findAll()) customerCombo.addItem(c);
        } catch (Exception e) { error(e); }
    }

    private void load() {
        Customer c = (Customer) customerCombo.getSelectedItem();
        if (c == null) return;
        try {
            model.setRowCount(0);
            BigDecimal running = BigDecimal.ZERO;
            for (LedgerService.Entry e : ledgerService.ledgerFor(c.getId())) {
                model.addRow(new Object[]{e.date, e.type, e.reference,
                        e.debit.toPlainString(), e.credit.toPlainString(),
                        e.balance.toPlainString()});
                running = e.balance;
            }
            balanceLabel.setText("Balance for " + c.getName() + ": " + running.toPlainString());
        } catch (Exception e) { error(e); }
    }

    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
