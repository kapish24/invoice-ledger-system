package com.ils.ui;

import com.ils.dao.CustomerDAO;
import com.ils.dao.InvoiceDAO;
import com.ils.dao.PaymentDAO;
import com.ils.service.LedgerService;

import javax.swing.*;
import java.awt.*;

/** Main hub with summary tiles and navigation to feature frames. */
public class DashboardFrame extends JFrame {

    private final JLabel customersLbl = tile("Customers", "0");
    private final JLabel invoicesLbl  = tile("Invoices",  "0");
    private final JLabel paymentsLbl  = tile("Payments",  "0");
    private final JLabel balanceLbl   = tile("Outstanding", "0.00");

    public DashboardFrame() {
        setTitle("Invoice & Ledger — Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 460);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel tiles = new JPanel(new GridLayout(1, 4, 12, 12));
        tiles.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        tiles.add(wrap(customersLbl));
        tiles.add(wrap(invoicesLbl));
        tiles.add(wrap(paymentsLbl));
        tiles.add(wrap(balanceLbl));
        add(tiles, BorderLayout.NORTH);

        JPanel nav = new JPanel(new GridLayout(2, 3, 12, 12));
        nav.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        nav.add(navBtn("Customers", () -> new CustomerFrame(this).setVisible(true)));
        nav.add(navBtn("New Invoice", () -> new InvoiceFrame(this).setVisible(true)));
        nav.add(navBtn("Record Payment", () -> new PaymentFrame(this).setVisible(true)));
        nav.add(navBtn("Ledger", () -> new LedgerFrame(this).setVisible(true)));
        nav.add(navBtn("Refresh", this::refresh));
        nav.add(navBtn("Logout", () -> {
            dispose();
            new LoginFrame().setVisible(true);
        }));
        add(nav, BorderLayout.CENTER);

        refresh();
    }

    public final void refresh() {
        try {
            customersLbl.setText(html("Customers", String.valueOf(new CustomerDAO().count())));
            invoicesLbl.setText(html("Invoices",  String.valueOf(new InvoiceDAO().count())));
            paymentsLbl.setText(html("Payments",  String.valueOf(new PaymentDAO().count())));
            balanceLbl.setText(html("Outstanding", new LedgerService().outstandingBalance().toPlainString()));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load stats:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel tile(String title, String value) {
        JLabel l = new JLabel(html(title, value), SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.PLAIN, 14f));
        return l;
    }
    private String html(String title, String value) {
        return "<html><div style='text-align:center'>"
                + "<div style='font-size:11px;color:#666'>" + title + "</div>"
                + "<div style='font-size:22px;font-weight:bold'>" + value + "</div>"
                + "</div></html>";
    }
    private JPanel wrap(JLabel l) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDDDDDD)),
                BorderFactory.createEmptyBorder(16, 8, 16, 8)));
        p.setBackground(Color.WHITE);
        p.add(l, BorderLayout.CENTER);
        return p;
    }
    private JButton navBtn(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 14f));
        b.addActionListener(e -> action.run());
        return b;
    }
}
