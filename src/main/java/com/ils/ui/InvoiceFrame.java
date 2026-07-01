package com.ils.ui;

import com.ils.dao.CustomerDAO;
import com.ils.model.Customer;
import com.ils.model.Invoice;
import com.ils.model.InvoiceItem;
import com.ils.service.InvoiceService;
import com.ils.util.PDFGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Create-invoice screen: pick customer, add line items, save, optionally export PDF. */
public class InvoiceFrame extends JFrame {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final InvoiceService invoiceService = new InvoiceService();
    private final DashboardFrame parent;

    private final JComboBox<Customer> customerCombo = new JComboBox<>();
    private final JTextField itemNameField = new JTextField(15);
    private final JTextField qtyField = new JTextField(5);
    private final JTextField priceField = new JTextField(8);
    private final DefaultTableModel itemsModel = new DefaultTableModel(
            new Object[]{"Item", "Qty", "Price", "Total"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable itemsTable = new JTable(itemsModel);
    private final JLabel totalLabel = new JLabel("Total: 0.00");

    private final List<InvoiceItem> items = new ArrayList<>();

    public InvoiceFrame(DashboardFrame parent) {
        this.parent = parent;
        setTitle("New Invoice");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 540);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Customer:"));
        top.add(customerCombo);
        add(top, BorderLayout.NORTH);

        JPanel itemForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        itemForm.setBorder(BorderFactory.createTitledBorder("Add Item"));
        itemForm.add(new JLabel("Item:"));   itemForm.add(itemNameField);
        itemForm.add(new JLabel("Qty:"));    itemForm.add(qtyField);
        itemForm.add(new JLabel("Price:"));  itemForm.add(priceField);
        JButton addItem = new JButton("Add");
        JButton delItem = new JButton("Remove Selected");
        itemForm.add(addItem); itemForm.add(delItem);

        JPanel center = new JPanel(new BorderLayout(6, 6));
        center.add(itemForm, BorderLayout.NORTH);
        center.add(new JScrollPane(itemsTable), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        south.add(totalLabel, BorderLayout.WEST);
        JPanel btns = new JPanel();
        JButton save = new JButton("Save Invoice");
        JButton pdf  = new JButton("Save + Export PDF");
        JButton cancel = new JButton("Close");
        btns.add(save); btns.add(pdf); btns.add(cancel);
        south.add(btns, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);

        addItem.addActionListener(e -> addItem());
        delItem.addActionListener(e -> removeItem());
        save.addActionListener(e -> save(false));
        pdf.addActionListener(e -> save(true));
        cancel.addActionListener(e -> dispose());

        loadCustomers();
    }

    private void loadCustomers() {
        try {
            customerCombo.removeAllItems();
            for (Customer c : customerDAO.findAll()) customerCombo.addItem(c);
        } catch (Exception e) { error(e); }
    }

    private void addItem() {
        String name = itemNameField.getText().trim();
        if (name.isEmpty()) { info("Enter item name."); return; }
        int qty; BigDecimal price;
        try { qty = Integer.parseInt(qtyField.getText().trim()); }
        catch (NumberFormatException e) { info("Qty must be an integer."); return; }
        try { price = new BigDecimal(priceField.getText().trim()); }
        catch (NumberFormatException e) { info("Price must be numeric."); return; }
        if (qty <= 0 || price.signum() < 0) { info("Qty > 0 and price ≥ 0."); return; }

        InvoiceItem it = new InvoiceItem(name, qty, price);
        items.add(it);
        itemsModel.addRow(new Object[]{it.getItemName(), it.getQuantity(), it.getPrice(), it.getTotal()});
        itemNameField.setText(""); qtyField.setText(""); priceField.setText("");
        recalc();
    }

    private void removeItem() {
        int r = itemsTable.getSelectedRow();
        if (r < 0) return;
        items.remove(r);
        itemsModel.removeRow(r);
        recalc();
    }

    private void recalc() {
        BigDecimal sum = BigDecimal.ZERO;
        for (InvoiceItem it : items) sum = sum.add(it.getTotal());
        totalLabel.setText("Total: " + sum.toPlainString());
    }

    private void save(boolean exportPdf) {
        Customer c = (Customer) customerCombo.getSelectedItem();
        if (c == null) { info("Select a customer."); return; }
        if (items.isEmpty()) { info("Add at least one item."); return; }
        try {
            Invoice inv = invoiceService.createInvoice(c.getId(), new ArrayList<>(items));
            inv.setCustomerName(c.getName());
            info("Invoice " + inv.getInvoiceNumber() + " saved. Total: " + inv.getTotal());
            parent.refresh();

            if (exportPdf) {
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File(inv.getInvoiceNumber() + ".pdf"));
                if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    File out = PDFGenerator.generate(inv, c, fc.getSelectedFile());
                    info("PDF saved to:\n" + out.getAbsolutePath());
                }
            }
            dispose();
        } catch (Exception e) { error(e); }
    }

    private void info(String m) { JOptionPane.showMessageDialog(this, m); }
    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
