package campuscomponentnexus;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class WelcomeFrame extends JFrame {

    public WelcomeFrame() {
        setTitle("Welcome - Campus Component Nexus");
        setSize(650, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel headingLabel = new JLabel("Welcome to Campus Component Nexus", SwingConstants.CENTER);
        headingLabel.setFont(new Font("Arial", Font.BOLD, 20));
        headingLabel.setForeground(new Color(30, 60, 120));

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        String descText = "Campus Component Nexus is a platform that allows students to donate, lease, and sell electronic components. "
                + "It helps students access affordable resources while reducing electronic waste through reuse and sharing.";
        contentPanel.add(createWrappedTextArea(descText, new Font("Arial", Font.PLAIN, 13), new Color(50, 50, 50)));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        contentPanel.add(new JSeparator());
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        contentPanel.add(createSectionHeader("SDG 4 – Quality Education", new Color(46, 125, 50)));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(createBulletPoint("• Makes learning components affordable."));
        contentPanel.add(createBulletPoint("• Encourages resource sharing among students."));
        contentPanel.add(createBulletPoint("• Supports practical education."));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        contentPanel.add(createSectionHeader("SDG 12 – Responsible Consumption and Production", new Color(230, 81, 0)));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(createBulletPoint("• Promotes reuse of electronic components."));
        contentPanel.add(createBulletPoint("• Reduces electronic waste."));
        contentPanel.add(createBulletPoint("• Encourages sustainable consumption."));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        contentPanel.add(new JSeparator());
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        JPanel notePanel = new JPanel(new BorderLayout());
        notePanel.setBackground(new Color(255, 235, 238));
        notePanel.setBorder(BorderFactory.createLineBorder(new Color(255, 205, 210), 1));
        notePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        notePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        String noteText = "Note: Please use this platform responsibly. Do not post false listings or attempt to deceive other users.";
        JTextArea noteArea = createWrappedTextArea(noteText, new Font("Arial", Font.BOLD, 12), new Color(198, 40, 40));
        noteArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        notePanel.add(noteArea, BorderLayout.CENTER);
        
        contentPanel.add(notePanel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton continueButton = new JButton("Continue to Dashboard");
        continueButton.setFont(new Font("Arial", Font.BOLD, 14));
        continueButton.setBackground(new Color(225, 235, 245)); 
        continueButton.setForeground(Color.BLACK); 
        continueButton.setFocusPainted(false);
        continueButton.setPreferredSize(new Dimension(220, 40));

        buttonPanel.add(continueButton);

        mainPanel.add(headingLabel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        continueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DashboardFrame().setVisible(true);
                dispose();
            }
        });
    }

    private JTextArea createWrappedTextArea(String text, Font font, Color color) {
        JTextArea textArea = new JTextArea(text);
        textArea.setFont(font);
        textArea.setForeground(color);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setOpaque(false);
        textArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        return textArea;
    }

    private JLabel createSectionHeader(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 15));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
    private JLabel createBulletPoint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setForeground(new Color(60, 60, 60));
        label.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}