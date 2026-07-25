package campuscomponentnexus;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class DashboardFrame extends JFrame {
    private JTable itemsTable;
    private DefaultTableModel tableModel;
    private ArrayList<String[]> sellerDetailsList = new ArrayList<>();

    public DashboardFrame() {
        setTitle("Campus Component Nexus Dashboard");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createLeftColumn(), createRightColumn());
        splitPane.setDividerLocation(240);
        splitPane.setDividerSize(5);
        splitPane.setEnabled(false);

        add(splitPane);

        refreshTable();
    }

    private JPanel createLeftColumn() {
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        leftPanel.setBackground(new Color(245, 247, 250));

        JLabel headerLabel = new JLabel("List Your Item");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton donateButton = createStyledButton("Donate Item", new Color(46, 125, 50));
        JButton leaseButton = createStyledButton("Lease Item", new Color(230, 81, 0));
        JButton sellButton = createStyledButton("Sell Item", new Color(21, 101, 192));

        donateButton.addActionListener(e -> openListingPage("Donate"));
        leaseButton.addActionListener(e -> openListingPage("Lease"));
        sellButton.addActionListener(e -> openListingPage("Sell"));

        leftPanel.add(headerLabel);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        leftPanel.add(donateButton);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        leftPanel.add(leaseButton);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        leftPanel.add(sellButton);
        leftPanel.add(Box.createVerticalGlue());

        return leftPanel;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(200, 45));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(bg);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        return button;
    }

    private JPanel createRightColumn() {
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel headerLabel = new JLabel("Available Items");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));

        String[] columnNames = {"Item Name", "Type", "Price (INR)", "Description", "Lease Duration", "Seller Name"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemsTable = new JTable(tableModel);
        itemsTable.setRowHeight(25);
        itemsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        itemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(itemsTable);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton contactButton = new JButton("Contact Seller of Selected Item");
        contactButton.setBackground(new Color(60, 60, 60));
        contactButton.setForeground(Color.BLACK);
        contactButton.setFont(new Font("Arial", Font.BOLD, 13));
        contactButton.setFocusPainted(false);

        contactButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showSellerContactDialog();
            }
        });

        actionPanel.add(contactButton);

        rightPanel.add(headerLabel, BorderLayout.NORTH);
        rightPanel.add(scrollPane, BorderLayout.CENTER);
        rightPanel.add(actionPanel, BorderLayout.SOUTH);

        return rightPanel;
    }

    private void openListingPage(String listingType) {
        new ItemListingFrame(this, listingType).setVisible(true);
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        sellerDetailsList.clear();

        String sql = "SELECT * FROM items ORDER BY item_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (conn == null) return;

            while (rs.next()) {
                String name = rs.getString("item_name");
                String type = rs.getString("listing_type");
                double price = rs.getDouble("price");
                String desc = rs.getString("description");
                String duration = rs.getString("lease_duration");
                if (duration == null || duration.isEmpty()) duration = "N/A";
                String seller = rs.getString("seller_name");

                tableModel.addRow(new Object[]{name, type, String.format("%.2f", price), desc, duration, seller});

                sellerDetailsList.add(new String[]{
                    seller,
                    rs.getString("seller_email"),
                    rs.getString("seller_phone")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching items: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSellerContactDialog() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] details = sellerDetailsList.get(selectedRow);
        String message = "Seller Contact Details:\n\n"
                + "Name: " + details[0] + "\n"
                + "Email: " + details[1] + "\n"
                + "Phone: " + details[2];

        JOptionPane.showMessageDialog(this, message, "Contact Seller", JOptionPane.INFORMATION_MESSAGE);
    }
}