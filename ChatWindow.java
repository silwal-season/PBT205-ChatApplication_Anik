package com.chat;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ChatWindow extends JFrame implements MessageListener {

    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private DefaultListModel<String> activeUsersModel;
    private JList<String> activeUsersList;

    private String username;
    private String room;
    private String host;
    private int port;

    private ChatPublisher publisher;
    private ChatConsumer consumer;

    public ChatWindow(String username, String room, String host, int port) {

        this.username = username;
        this.room = room;
        this.host = host;
        this.port = port;

        setTitle("ConnectSphere - " + room + " (" + username + ")");
        setSize(700, 500);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        chatArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(chatArea);

        activeUsersModel = new DefaultListModel<>();
        activeUsersList = new JList<>(activeUsersModel);
        activeUsersList.setFixedCellWidth(150);
        JScrollPane userScrollPane = new JScrollPane(activeUsersList);
        userScrollPane.setBorder(BorderFactory.createTitledBorder("Active Users"));

        messageField = new JTextField();
        messageField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sendButton = new JButton("Send");

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(scrollPane, BorderLayout.CENTER);
        add(userScrollPane, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        try {
            publisher = new ChatPublisher(host, port, room);
            consumer = new ChatConsumer(host, port, username, room, this);
            consumer.startListening();
            
            // Notify others that we joined
            publisher.sendJoin(username);
            activeUsersModel.addElement(username);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unable to connect to RabbitMQ:\n" + e.getMessage());
            dispose();
            return;
        }

        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    if (publisher != null) {
                        publisher.sendLeave(username);
                    }
                    RabbitConnection.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                dispose();
                System.exit(0);
            }
        });

        setVisible(true);
    }

    private void sendMessage() {
        String text = messageField.getText().trim();
        if (text.isEmpty()) {
            return;
        }

        try {
            if (text.startsWith("/msg ")) {
                String[] parts = text.split(" ", 3);
                if (parts.length == 3) {
                    String recipient = parts[1];
                    String dmText = parts[2];
                    publisher.sendDirectMessage(username, dmText, recipient);
                    // Also echo to ourselves
                    chatArea.append(String.format("[Direct to %s]: %s\n", recipient, dmText));
                } else {
                    chatArea.append("System: Invalid direct message format. Use /msg username message\n");
                }
            } else {
                publisher.sendChat(username, text);
            }
            messageField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to send message.");
        }
    }

    @Override
    public void onMessage(Message message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = message.getTimestamp() != null ? "[" + message.getTimestamp() + "] " : "";
            
            if (message.getType() == MessageType.JOIN) {
                if (!activeUsersModel.contains(message.getUsername())) {
                    activeUsersModel.addElement(message.getUsername());
                }
                chatArea.append(timestamp + "*** " + message.getMessage() + " ***\n");
            } else if (message.getType() == MessageType.LEAVE) {
                activeUsersModel.removeElement(message.getUsername());
                chatArea.append(timestamp + "*** " + message.getMessage() + " ***\n");
            } else if (message.getType() == MessageType.DIRECT_MESSAGE) {
                chatArea.append(timestamp + "(Direct from " + message.getUsername() + "): " + message.getMessage() + "\n");
            } else {
                chatArea.append(timestamp + message.getUsername() + ": " + message.getMessage() + "\n");
            }

            // Auto-scroll
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
}