import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI; // Required for custom button shape

public class ChatClientEX {
    private static BufferedReader in;
    private static PrintWriter out;
    private static JPanel chatPanel;
    private static String username;
    private static JFrame frame;
    
    // Aesthetic Dark Theme Colors based on specifications
    private static Color WHATSAPP_GREEN = new Color(7, 94, 84); // Header color (classic WhatsApp)
    private static Color PRIMARY_GREEN = new Color(37, 211, 102); // Primary Action/Send Button (Vibrant Green)
    private static Color CHAT_BG = new Color(11, 20, 26); // Dark background (#0B141A)
    private static Color BUBBLE_OUT = new Color(0, 95, 77); // Outgoing message bubble (Dark Teal #005F4D)
    private static Color BUBBLE_IN = new Color(32, 44, 51); // Incoming message bubble (Dark Gray #202C33)
    private static Color INPUT_AREA_BG = new Color(19, 28, 33); // Input panel overall background
    private static Color INPUT_FIELD_BG = new Color(32, 44, 51); // Input field background
    private static Color TEXT_PRIMARY = new Color(230, 230, 230); // Primary text color (Light)
    private static Color TEXT_SECONDARY = new Color(168, 168, 168); // Secondary text color (Grayish)
    private static Color DATE_HEADER_BG = new Color(27, 40, 48); // Cleaner date header background

    // Formatters
    private static final DateTimeFormatter TIME_FORMATTER = 
        DateTimeFormatter.ofPattern("hh:mm a");
    
    private static String lastDateHeader = "";

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Ignore if not available
        }

        username = JOptionPane.showInputDialog("Enter your name:");
        if (username == null || username.trim().isEmpty()) {
            System.exit(0);
        }
        String serverIP = JOptionPane.showInputDialog("Enter Server IP (e.g., localhost):");
        if (serverIP == null || serverIP.trim().isEmpty()) {
             System.exit(0);
        }

        frame = new JFrame("WhatsApp-Chat - " + username);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(420, 750);
        frame.setLayout(new BorderLayout());

        JPanel headerPanel = createAppHeader();

        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS)); 
        chatPanel.setBackground(CHAT_BG); // Apply Dark Background

        JScrollPane scrollPane = new JScrollPane(chatPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        // Custom Dark Scrollbar UI (Improved Visual Elements)
        scrollPane.getVerticalScrollBar().setBackground(CHAT_BG);
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(60, 60, 60);
                this.trackColor = CHAT_BG;
            }
            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }
            @Override  
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }
            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
        });
        frame.add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = createInputPanel();
        frame.add(inputPanel, BorderLayout.SOUTH);

        addDateHeader(LocalDateTime.now());
        loadChatHistory();

        addTabBar(headerPanel);
        frame.setVisible(true);

        connectToServer(serverIP, username, inputPanel);
    }
    
    // --- UI Component Builders ---

    private static JPanel createAppHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WHATSAPP_GREEN); 
        header.setPreferredSize(new Dimension(frame.getWidth(), 55));
        header.setBorder(new EmptyBorder(12, 15, 8, 15));

        JLabel title = new JLabel("My Chat App");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        
        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        iconPanel.setOpaque(false);
        
        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        searchIcon.setForeground(Color.WHITE);
        searchIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel menuIcon = new JLabel("⋮");
        menuIcon.setFont(new Font("Segoe UI", Font.BOLD, 22));
        menuIcon.setForeground(Color.WHITE);
        menuIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        iconPanel.add(searchIcon);
        iconPanel.add(menuIcon);

        header.add(title, BorderLayout.WEST);
        header.add(iconPanel, BorderLayout.EAST);
        return header;
    }

    private static void addTabBar(JPanel header) {
        JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        tabBar.setBackground(WHATSAPP_GREEN);
        tabBar.setPreferredSize(new Dimension(frame.getWidth(), 45));
        tabBar.setBorder(new EmptyBorder(0, 5, 0, 0));

        // Use only CAMERA and CHATS as per recent conversation context
        String[] tabs = {"CAMERA", "CHATS"};
        for (String tab : tabs) {
            JLabel tabLabel = new JLabel(tab, SwingConstants.CENTER);
            tabLabel.setForeground(Color.WHITE);
            tabLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            
            if (tab.equals("CHATS")) {
                tabLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, Color.WHITE));
                tabLabel.setPreferredSize(new Dimension(80, 45));
            } else {
                tabLabel.setBorder(new EmptyBorder(0, 0, 0, 0));
                tabLabel.setPreferredSize(new Dimension(90, 45)); 
            }
            
            tabLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            tabBar.add(tabLabel);
        }
        
        JPanel combinedHeader = new JPanel();
        combinedHeader.setLayout(new BoxLayout(combinedHeader, BoxLayout.Y_AXIS));
        combinedHeader.add(header);
        combinedHeader.add(tabBar);
        frame.add(combinedHeader, BorderLayout.NORTH);  
    }

    /**
     * Enhanced Input Area: Dark themed, circular send button, emoji/attachment buttons.
     */
    private static JPanel createInputPanel() {
        JTextField inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        inputField.setBackground(INPUT_FIELD_BG);
        inputField.setForeground(TEXT_PRIMARY);
        inputField.setCaretColor(TEXT_PRIMARY);
        inputField.setBorder(new EmptyBorder(10, 5, 10, 5));

        // --- Circular Send Button (Modern Send Button) ---
        JButton sendButton = new JButton("➔"); // Unicode Right Arrow (or use a simple 'S')
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 22)); 
        sendButton.setBackground(PRIMARY_GREEN);
        sendButton.setForeground(Color.WHITE);
        sendButton.setBorder(null);
        sendButton.setPreferredSize(new Dimension(50, 50)); // Professional 50x50px size
        sendButton.setFocusPainted(false);
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Custom UI to ensure the button is perfectly circular
        sendButton.setUI(new BasicButtonUI() {
            @Override
            public void installUI(JComponent c) {
                super.installUI(c);
                ((AbstractButton) c).setOpaque(false);
            }
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw circle
                g2.setColor(sendButton.getBackground());
                g2.fillOval(0, 0, c.getWidth(), c.getHeight());
                
                // Translate slightly to align icon better within the circle
                g2.translate(-2, 0); 
                super.paint(g2, c);
                g2.dispose();
            }
        });
        
        // Hover effect (lightens on mouse over)
        Color originalColor = PRIMARY_GREEN;
        Color hoverColor = originalColor.brighter();
        sendButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { sendButton.setBackground(hoverColor); }
            public void mouseExited(MouseEvent e) { sendButton.setBackground(originalColor); }
        });
        
        // --- Attachment and Emoji Buttons (Enhanced Input Area) ---
        
        // Emoji button (😊) on the left
        JButton emojiButton = new JButton("😊"); 
        emojiButton.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        emojiButton.setForeground(TEXT_SECONDARY);
        emojiButton.setContentAreaFilled(false);
        emojiButton.setFocusPainted(false);
        emojiButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        emojiButton.setBorder(new EmptyBorder(0, 5, 0, 5)); 

        // Attachment button (📎) on the right
        JButton attachmentButton = new JButton("📎"); 
        attachmentButton.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        attachmentButton.setForeground(TEXT_SECONDARY);
        attachmentButton.setContentAreaFilled(false);
        attachmentButton.setFocusPainted(false);
        attachmentButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        attachmentButton.setBorder(new EmptyBorder(0, 0, 0, 10)); 
        attachmentButton.addActionListener(e -> showAttachmentPopup());
        
        // Text input area wrapper (for rounding and grouping input field + inner buttons)
        JPanel textInputWrapper = new JPanel(new BorderLayout(0, 0));
        textInputWrapper.setBackground(INPUT_FIELD_BG);
        // Rounded corners with subtle borders
        textInputWrapper.setBorder(new LineBorder(INPUT_FIELD_BG, 10, true)); 
        
        // Add emoji button to the left
        JPanel emojiWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        emojiWrapper.setOpaque(false);
        emojiWrapper.add(emojiButton);
        textInputWrapper.add(emojiWrapper, BorderLayout.WEST);

        // Add input field in the center
        textInputWrapper.add(inputField, BorderLayout.CENTER);

        // Add attachment button to the right
        JPanel attachmentWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        attachmentWrapper.setOpaque(false);
        attachmentWrapper.add(attachmentButton);
        textInputWrapper.add(attachmentWrapper, BorderLayout.EAST);


        // Outer Input Panel (Text Wrapper + Send Button)
        JPanel inputPanel = new JPanel(new BorderLayout(8, 8)); 
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8)); // Better spacing and padding
        inputPanel.setBackground(INPUT_AREA_BG);

        inputPanel.add(textInputWrapper, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        
        inputPanel.putClientProperty("inputField", inputField);
        inputPanel.putClientProperty("sendButton", sendButton);

        return inputPanel;
    }
    
    /**
     * Better Attachment Modal: Professional popup with 4 options.
     */
    private static void showAttachmentPopup() {
        JDialog dialog = new JDialog(frame, "Attach Media", true);
        dialog.setLayout(new GridLayout(4, 1, 5, 5));
        dialog.setSize(220, 200);
        dialog.setLocationRelativeTo(frame);
        
        // Dark themed modal background
        dialog.getContentPane().setBackground(INPUT_AREA_BG.brighter()); 
        dialog.getRootPane().setBorder(new LineBorder(TEXT_SECONDARY.darker(), 1));
        
        String[] options = {"📷 Camera", "🖼️ Gallery", "📄 Document", "📍 Location"};
        for (String option : options) {
            JButton btn = new JButton(option);
            // Professional styling for buttons
            btn.setBackground(BUBBLE_IN); 
            btn.setForeground(TEXT_PRIMARY);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            btn.setFocusPainted(false);
            btn.setBorder(new EmptyBorder(10, 15, 10, 15));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> dialog.dispose());
            dialog.add(btn);
        }
        
        dialog.setVisible(true);
    }
    
    // --- Message Rendering Logic ---

    private static void addDateHeader(LocalDateTime dateTime) {
        String dateStr = dateTime.toLocalDate().toString();
        
        if (dateStr.equals(lastDateHeader)) {
            return;
        }
        
        lastDateHeader = dateStr;
        String displayDate;
        
        if (dateTime.toLocalDate().equals(LocalDateTime.now().toLocalDate())) {
            displayDate = "TODAY";
        } else if (dateTime.toLocalDate().equals(LocalDateTime.now().toLocalDate().minusDays(1))) {
            displayDate = "YESTERDAY";
        } else {
            displayDate = dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")).toUpperCase();
        }
        
        JLabel dateLabel = new JLabel(displayDate);
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        dateLabel.setForeground(TEXT_SECONDARY); 
        dateLabel.setOpaque(true);
        dateLabel.setBackground(DATE_HEADER_BG); // Cleaner date headers with dark background
        dateLabel.setBorder(new EmptyBorder(4, 12, 4, 12));
        
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        datePanel.setOpaque(false);
        datePanel.add(dateLabel);
        
        chatPanel.add(datePanel);
        chatPanel.add(Box.createVerticalStrut(8));
    }
    
    private static void addMessage(String fullMessage, boolean isOwn) {
        addMessage(fullMessage, isOwn, LocalDateTime.now());
    }
    
    /**
     * Renders a message bubble using dark theme colors and professional alignment.
     */
    private static void addMessage(String fullMessage, boolean isOwn, LocalDateTime timestamp) {
        SwingUtilities.invokeLater(() -> {
            
            addDateHeader(timestamp);

            String displayedText = fullMessage;
            String senderName = null;

            if (!isOwn) {
                int colonIndex = fullMessage.indexOf(':');
                if (colonIndex > 0) {
                    senderName = fullMessage.substring(0, colonIndex).trim();
                    displayedText = fullMessage.substring(colonIndex + 1).trim();
                } else {
                    senderName = "Unknown";
                }
            } else {
                // Ensure only the message content is displayed in the bubble for 'You'
                displayedText = fullMessage.replaceFirst("^" + username + ":", "").replaceFirst("You:", "").trim();
            }

            // 1. Core Text Area
            JTextArea text = new JTextArea(displayedText);
            text.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Consistent font sizing
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setEditable(false);
            text.setOpaque(false);
            text.setForeground(TEXT_PRIMARY); // Better color contrast for readability
            
            // Set max width for the text area (Crucial for professional scaling)
            int maxTextWidth = (int) (frame.getWidth() * 0.70) - 40; 
            text.setMaximumSize(new Dimension(maxTextWidth, Short.MAX_VALUE));
            
            // 2. Timestamp and Status Panel
            JLabel timeLabel = new JLabel(timestamp.format(TIME_FORMATTER));
            timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            timeLabel.setForeground(TEXT_SECONDARY);
            
            JLabel statusLabel = new JLabel("✓"); 
            statusLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 10));
            statusLabel.setForeground(new Color(77, 137, 240)); 
            
            JPanel timeAndStatus = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
            timeAndStatus.setOpaque(false);
            timeAndStatus.add(timeLabel);
            if (isOwn) {
                 timeAndStatus.add(statusLabel); 
            }
            
            // Panel to hold message content vertically (Name, then Text/Time)
            JPanel messageContent = new JPanel();
            messageContent.setLayout(new BoxLayout(messageContent, BoxLayout.Y_AXIS));
            messageContent.setOpaque(false);
            
            // Add Name Label (Incoming only)
             if (!isOwn && senderName != null) {
                JLabel nameLabel = new JLabel(senderName);
                nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                nameLabel.setForeground(PRIMARY_GREEN); 
                nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                nameLabel.setBorder(new EmptyBorder(0, 0, 2, 0));
                messageContent.add(nameLabel);
            }
            
            // Panel to ensure timestamp aligns correctly below or next to the text
            JPanel textAndMeta = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            textAndMeta.setOpaque(false);
            textAndMeta.add(text);
            textAndMeta.add(Box.createHorizontalStrut(8)); 
            textAndMeta.add(timeAndStatus);
            
            messageContent.add(textAndMeta);


            // 3. Final Bubble Container (Applies specified dark mode colors and rounding)
            Color bubbleColor = isOwn ? BUBBLE_OUT : BUBBLE_IN; // Dark teal or Dark gray
            
            JPanel bubble = new JPanel(new BorderLayout()); 
            bubble.add(messageContent, BorderLayout.CENTER); 
            bubble.setBackground(bubbleColor);

            // Padding and Rounding 
            bubble.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(bubbleColor, 10, true), // Inner padding and rounding
                new EmptyBorder(0, 0, 0, 0)
            ));
            
            // Ensure the bubble hugs the content width
            bubble.setMaximumSize(bubble.getPreferredSize());
            bubble.setAlignmentX(isOwn ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);

            // 4. Alignment Panel (Uses Glue for professional left/right placement)
            JPanel alignmentPanel = new JPanel();
            alignmentPanel.setLayout(new BoxLayout(alignmentPanel, BoxLayout.X_AXIS));
            alignmentPanel.setOpaque(false);
            
            if (isOwn) {
                // Outgoing: Glue on the left, Bubble on the right
                alignmentPanel.add(Box.createHorizontalGlue());
                alignmentPanel.add(bubble);
                alignmentPanel.add(Box.createHorizontalStrut(8)); // Right edge padding
            } else {
                // Incoming: Padding on the left, Avatar, Bubble, Glue on the right
                alignmentPanel.add(Box.createHorizontalStrut(8)); // Left edge padding
                
                // Add an optional Avatar 
                JLabel avatar = new JLabel("👤");
                avatar.setFont(new Font("Segoe UI", Font.PLAIN, 28));
                avatar.setForeground(TEXT_SECONDARY);
                avatar.setAlignmentY(Component.BOTTOM_ALIGNMENT); 
                alignmentPanel.add(avatar);
                alignmentPanel.add(Box.createHorizontalStrut(8));
                
                alignmentPanel.add(bubble);
                alignmentPanel.add(Box.createHorizontalGlue());
            }
            
            chatPanel.add(alignmentPanel);
            chatPanel.add(Box.createVerticalStrut(2)); 
            chatPanel.revalidate();
            chatPanel.repaint();
            
            // Scroll to bottom
            JScrollBar vertical = ((JScrollPane) chatPanel.getParent().getParent()).getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private static void addSystemMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            JLabel label = new JLabel(message, SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            label.setForeground(TEXT_SECONDARY);
            
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
            wrapper.setOpaque(false);
            wrapper.add(label);
            
            chatPanel.add(wrapper);
            chatPanel.add(Box.createVerticalStrut(5));
            chatPanel.revalidate();
        });
    }
    
    // --- Networking and SQL Logic (Unchanged) ---

    private static void connectToServer(String serverIP, String username, JPanel inputPanel) {
        JTextField inputField = (JTextField) inputPanel.getClientProperty("inputField");
        JButton sendButton = (JButton) inputPanel.getClientProperty("sendButton");
        
        try {
            Socket socket = new Socket(serverIP, 1234);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Send username to server first
            out.println(username);
            addSystemMessage("✅ Connected to server.");

            sendButton.addActionListener(e -> sendMessage(inputField));
            inputField.addActionListener(e -> sendMessage(inputField));

            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        if (!msg.startsWith(username + ":")) {  
                            addMessage(msg, false);
                        }
                    }
                } catch (IOException e) {
                    addSystemMessage("⚠️ Connection lost.");
                }
            }).start();

        } catch (IOException e) {
            addSystemMessage("❌ Could not connect. Server offline or IP wrong.");
        }
    }
    
    private static void sendMessage(JTextField inputField) {
        String message = inputField.getText().trim();
        if (!message.isEmpty()) {
            out.println(username + ": " + message);  
            addMessage("You: " + message, true);  
            inputField.setText("");
        }
    }

    private static void loadChatHistory() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/chatdb", "root", ""
            );
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT username, message, timestamp FROM messages ORDER BY timestamp ASC"
            ); 

            // Temporary variable to reset date header logic for history loading
            String tempLastDateHeader = lastDateHeader;
            lastDateHeader = ""; 

            while (rs.next()) {
                String name = rs.getString("username");
                String msg = rs.getString("message");
                Timestamp ts = rs.getTimestamp("timestamp");
                LocalDateTime timestamp = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                
                String fullMsg = name + ": " + msg; 
                boolean isOwn = name.equals(username);  
                addMessage(fullMsg, isOwn, timestamp); 
            }
            
            // Restore actual last date header after loading
            lastDateHeader = tempLastDateHeader;

            conn.close();
        } catch (Exception e) {
            addSystemMessage("⚠️ History Load Error: Check DB connection details.");
        }
    }
}