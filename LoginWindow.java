package com.chat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginWindow extends JFrame {

    public LoginWindow() {
        setTitle("ConnectSphere Login");
        setSize(450, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(9, 1, 10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        Font labelFont = new Font("SansSerif", Font.BOLD, 14);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 14);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(labelFont);
        JTextField usernameField = new JTextField();
        usernameField.setFont(fieldFont);

        JLabel roomLabel = new JLabel("Room:");
        roomLabel.setFont(labelFont);

        String[] rooms = {"General", "Study", "Gaming", "Sports"};
        JComboBox<String> roomBox = new JComboBox<>(rooms);
        roomBox.setFont(fieldFont);

        JLabel hostLabel = new JLabel("RabbitMQ Host:");
        hostLabel.setFont(labelFont);
        JTextField hostField = new JTextField("localhost");
        hostField.setFont(fieldFont);

        JLabel portLabel = new JLabel("RabbitMQ Port:");
        portLabel.setFont(labelFont);
        JTextField portField = new JTextField("5672");
        portField.setFont(fieldFont);

        JButton loginButton = new JButton("Join Chat");
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        loginButton.setBackground(new Color(60, 130, 240));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        mainPanel.add(userLabel);
        mainPanel.add(usernameField);
        mainPanel.add(roomLabel);
        mainPanel.add(roomBox);
        mainPanel.add(hostLabel);
        mainPanel.add(hostField);
        mainPanel.add(portLabel);
        mainPanel.add(portField);
        mainPanel.add(loginButton);

        add(mainPanel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a username.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String room = roomBox.getSelectedItem().toString();
            String host = hostField.getText().trim();

            int port;
            try {
                port = Integer.parseInt(portField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid port number.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            new ChatWindow(username, room, host, port);
            dispose();
        });

        setVisible(true);
    }
}