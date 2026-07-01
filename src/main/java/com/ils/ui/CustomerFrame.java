package com.ils.ui;

import com.ils.dao.CustomerDAO;
import com.ils.model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** CRUD screen for customers with a live-search text field. */
public class CustomerFrame extends JFrame {

    private final CustomerDAO dao = new CustomerDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Phone", "Address"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(20);
    private final JTextField nameField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField addressField = new JTextField(20);

    private final DashboardFrame parent;
    private Integer selectedId = null;

    public CustomerFrame(DashboardFrame parent) {
        this.parent = parent;
        setTitle("Customers");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 520);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        // top: search
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(searchField);
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");
        top.add(searchBtn); top.add(clearBtn);
        add(top, BorderLayout.NORTH);

        // center: table
        add(new JScrollPane(table), BorderLayout.CENTER);

        // right: form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Customer"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,4,4,4); g.anchor = GridBagConstraints.WEST;
        g.gridx=0; g.gridy=0; form.add(new JLabel("Name:"), g);
        g.gridx=1; form.add(nameField, g);
        g.gridx=0; g.gridy=1; form.add(new JLabel("Phone:"), g);
        g.gridx=1; form.add(phoneField, g);
        g.gridx=0; g.gridy=2; form.add(new JLabel("Address:"), g);
        g.gridx=1; form.add(addressField, g);

        JPanel actions = new JPanel(new GridLayout(4, 1, 6, 6));
        JButton addBtn = new JButton("Add");
        JButton updBtn = new JButton("Update");
        JButton delBtn = new JButton("Delete");
        JButton clrBtn = new JButton("New");
        actions.add(addBtn); actions.add(updBtn); actions.add(delBtn); actions.add(clrBtn);

        JPanel east = new JPanel(new BorderLayout(6, 6));
        east.add(form, BorderLayout.NORTH);
        east.add(actions, BorderLayout.CENTER);
        east.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 8));
        add(east, BorderLayout.EAST);

        // events
        searchBtn.addActionListener(e -> reload(searchField.getText()));
        clearBtn.addActionListener(e -> { searchField.setText(""); reload(""); });
        addBtn.addActionListener(e -> add());
        updBtn.addActionListener(e -> update());
        delBtn.addActionListener(e -> delete());
        clrBtn.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> onSelect());

        reload("");
    }

    private void reload(String keyword) {
        try {
            List<Customer> list = dao.search(keyword);
            model.setRowCount(0);
            for (Customer c : list)
                model.addRow(new Object[]{c.getId(), c.getName(), c.getPhone(), c.getAddress()});
        } catch (Exception ex) { error(ex); }
    }

    private void onSelect() {
        int r = table.getSelectedRow();
        if (r < 0) { selectedId = null; return; }
        selectedId = (Integer) model.getValueAt(r, 0);
        nameField.setText(str(model.getValueAt(r, 1)));
        phoneField.setText(str(model.getValueAt(r, 2)));
        addressField.setText(str(model.getValueAt(r, 3)));
    }

    private void add() {
        if (!validateForm()) return;
        try {
            Customer c = new Customer(0, nameField.getText().trim(),
                    phoneField.getText().trim(), addressField.getText().trim());
            dao.insert(c);
            clearForm(); reload(searchField.getText()); parent.refresh();
        } catch (Exception ex) { error(ex); }
    }

    private void update() {
        if (selectedId == null) { info("Select a customer first."); return; }
        if (!validateForm()) return;
        try {
            Customer c = new Customer(selectedId, nameField.getText().trim(),
                    phoneField.getText().trim(), addressField.getText().trim());
            dao.update(c);
            reload(searchField.getText());
        } catch (Exception ex) { error(ex); }
    }

    private void delete() {
        if (selectedId == null) { info("Select a customer first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete customer #" + selectedId + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(selectedId);
            clearForm(); reload(searchField.getText()); parent.refresh();
        } catch (Exception ex) { error(ex); }
    }

    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty()) { info("Name is required."); return false; }
        return true;
    }
    private void clearForm() {
        selectedId = null; table.clearSelection();
        nameField.setText(""); phoneField.setText(""); addressField.setText("");
    }
    private String str(Object o) { return o == null ? "" : o.toString(); }
    private void info(String m) { JOptionPane.showMessageDialog(this, m); }
    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
