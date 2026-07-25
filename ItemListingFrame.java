package campuscomponentnexus;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.*;

public class ItemListingFrame extends JFrame {
    private JTextField itemNameField, listingTypeField, priceField, leaseDurationField;
    private JTextField sellerNameField, sellerEmailField, sellerPhoneField;
    private JTextArea descriptionArea;
    private JButton submitButton, cancelButton;

    private DashboardFrame dashboard;
    private String listingType;

    public ItemListingFrame(DashboardFrame dashboard, String listingType) {
        this.dashboard = dashboard;
        this.listingType = listingType;

        setTitle("List an Item - " + listingType);
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(dashboard);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel titleLabel = new JLabel("Enter Item Details (" + listingType + ")", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(30, 60, 120));

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 8, 10));

        formPanel.add(new JLabel("Item Name: *"));
        itemNameField = new JTextField();
        formPanel.add(itemNameField);

        formPanel.add(new JLabel("Listing Type:"));
        listingTypeField = new JTextField(listingType);
        listingTypeField.setEditable(false);
        listingTypeField.setBackground(new Color(230, 230, 230));
        formPanel.add(listingTypeField);

        formPanel.add(new JLabel("Price (INR): *"));
        priceField = new JTextField(listingType.equals("Donate") ? "0.00" : "");
        if (listingType.equals("Donate")) priceField.setEditable(false);
        formPanel.add(priceField);

        formPanel.add(new JLabel("Lease Duration: " + (listingType.equals("Lease") ? "*" : "(N/A)")));
        leaseDurationField = new JTextField();
        if (!listingType.equals("Lease")) {
            leaseDurationField.setText("N/A");
            leaseDurationField.setEditable(false);
            leaseDurationField.setBackground(new Color(230, 230, 230));
        }
        formPanel.add(leaseDurationField);

        formPanel.add(new JLabel("Seller Name: *"));
        sellerNameField = new JTextField();
        formPanel.add(sellerNameField);

        formPanel.add(new JLabel("Seller Email: *"));
        sellerEmailField = new JTextField();
        formPanel.add(sellerEmailField);

        formPanel.add(new JLabel("Seller Phone: *"));
        sellerPhoneField = new JTextField();
        formPanel.add(sellerPhoneField);

        formPanel.add(new JLabel("Description: *"));
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        formPanel.add(descScroll);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        submitButton = new JButton("Submit Listing");
        submitButton.setBackground(new Color(40, 160, 80));
        submitButton.setForeground(Color.BLACK);

        cancelButton = new JButton("Cancel");

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Action Listeners
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveItemListing();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    private void saveItemListing() {
        String name = itemNameField.getText().trim();
        String priceStr = priceField.getText().trim();
        String duration = leaseDurationField.getText().trim();
        String seller = sellerNameField.getText().trim();
        String email = sellerEmailField.getText().trim();
        String phone = sellerPhoneField.getText().trim();
        String desc = descriptionArea.getText().trim();

        if (name.isEmpty() || desc.isEmpty() || seller.isEmpty() || email.isEmpty() || phone.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all mandatory fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double price = 0.0;
        try {
            price = Double.parseDouble(priceStr);
            if (price < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price must be a valid positive number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (listingType.equals("Lease") && (duration.isEmpty() || duration.equals("N/A"))) {
            JOptionPane.showMessageDialog(this, "Lease Duration is required for Lease listings (e.g., '1 Semester' or '2 Weeks').", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO items (item_name, listing_type, price, description, lease_duration, seller_name, seller_email, seller_phone) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn == null) return;

            pstmt.setString(1, name);
            pstmt.setString(2, listingType);
            pstmt.setDouble(3, price);
            pstmt.setString(4, desc);
            pstmt.setString(5, duration);
            pstmt.setString(6, seller);
            pstmt.setString(7, email);
            pstmt.setString(8, phone);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Item Listed Successfully!");
                dashboard.refreshTable(); 
                dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}