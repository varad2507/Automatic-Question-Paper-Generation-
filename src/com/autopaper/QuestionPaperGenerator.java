package com.autopaper;

import com.autopaper.service.OtpEmailService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestionPaperGenerator {

    private static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=AutoQuestionPaperDB;encrypt=true;trustServerCertificate=true;";
    private static final String DB_USER = "sa";
    private static final String DB_PASS = "YourStrongPasswordHere";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    static class DatabaseManager {
        private static final Map<String, String> otpStore = new HashMap<>();

        public static Connection getConnection() throws SQLException {
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        }

        public static boolean validateUser(String username, String password) {
            String query = "SELECT 1 FROM dbo.Users WHERE username = ? AND password = ?";
            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Database Connection Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        public static boolean registerUser(String username, String password, String email, String phone) {
            String insertSql = "INSERT INTO dbo.Users (username, password, role) VALUES (?, ?, 'Teacher')";
            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                stmt.executeUpdate();
                return true;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }

        public static void sendOtp(String email) {
            String otp = OtpEmailService.generateOtp();
            otpStore.put(email.toLowerCase(), otp);
            OtpEmailService.sendOtp(email, otp);
        }

        public static boolean verifyOtp(String email, String otp) {
            String expected = otpStore.get(email.toLowerCase());
            return expected != null && expected.equals(otp);
        }
    }

    static class LoginFrame extends JFrame {
        private final JTextField userField = new JTextField();
        private final JPasswordField passField = new JPasswordField();
        private final JTextField emailField = new JTextField();
        private final JTextField phoneField = new JTextField();
        private final JTextField otpField = new JTextField();
        private final JButton loginButton = new JButton("Login");
        private final JButton registerButton = new JButton("Create New Account");
        private final JButton otpButton = new JButton("Send OTP");
        private final JPanel panel;
        private int titleYOffset = -50;
        private boolean registrationMode = false;
        private String pendingEmail = null;

        public LoginFrame() {
            setTitle("Secure System Access");
            setSize(470, 560);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setResizable(false);

            panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    GradientPaint gp = new GradientPaint(0, 0, new Color(24, 28, 36), 0, getHeight(), new Color(44, 52, 70));
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, getWidth(), getHeight());

                    g2d.setColor(new Color(0, 210, 255));
                    g2d.setFont(new Font("Segoe UI", Font.BOLD, 26));
                    FontMetrics fm = g2d.getFontMetrics();
                    int stringWidth = fm.stringWidth("EXAM SYSTEM LOGIN");
                    int x = (getWidth() - stringWidth) / 2;
                    g2d.drawString("EXAM SYSTEM LOGIN", x, titleYOffset);
                }
            };
            panel.setLayout(null);
            add(panel);

            JLabel userLabel = new JLabel("Username:");
            userLabel.setForeground(Color.WHITE);
            userLabel.setBounds(75, 95, 100, 25);
            userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(userLabel);

            userField.setBounds(75, 120, 320, 35);
            userField.setBackground(new Color(255, 255, 255));
            userField.setBorder(BorderFactory.createLineBorder(new Color(0, 210, 255), 1));
            panel.add(userField);

            JLabel passLabel = new JLabel("Password:");
            passLabel.setForeground(Color.WHITE);
            passLabel.setBounds(75, 165, 100, 25);
            passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(passLabel);

            passField.setBounds(75, 190, 320, 35);
            passField.setBackground(new Color(255, 255, 255));
            passField.setBorder(BorderFactory.createLineBorder(new Color(0, 210, 255), 1));
            panel.add(passField);

            JLabel emailLabel = new JLabel("Email:");
            emailLabel.setForeground(Color.WHITE);
            emailLabel.setBounds(75, 235, 100, 25);
            emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            emailLabel.setVisible(false);
            panel.add(emailLabel);
            emailField.setBounds(75, 260, 320, 35);
            emailField.setBackground(new Color(255, 255, 255));
            emailField.setBorder(BorderFactory.createLineBorder(new Color(0, 210, 255), 1));
            emailField.setVisible(false);
            panel.add(emailField);

            JLabel phoneLabel = new JLabel("Phone:");
            phoneLabel.setForeground(Color.WHITE);
            phoneLabel.setBounds(75, 305, 100, 25);
            phoneLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            phoneLabel.setVisible(false);
            panel.add(phoneLabel);
            phoneField.setBounds(75, 330, 320, 35);
            phoneField.setBackground(new Color(255, 255, 255));
            phoneField.setBorder(BorderFactory.createLineBorder(new Color(0, 210, 255), 1));
            phoneField.setVisible(false);
            panel.add(phoneField);

            otpField.setBounds(75, 375, 180, 35);
            otpField.setBackground(new Color(255, 255, 255));
            otpField.setBorder(BorderFactory.createLineBorder(new Color(0, 210, 255), 1));
            otpField.setVisible(false);
            panel.add(otpField);

            loginButton.setBounds(75, 420, 320, 40);
            loginButton.setBackground(new Color(0, 210, 255));
            loginButton.setForeground(Color.DARK_GRAY);
            loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            loginButton.setFocusPainted(false);
            panel.add(loginButton);

            registerButton.setBounds(75, 470, 320, 40);
            registerButton.setBackground(new Color(46, 204, 113));
            registerButton.setForeground(Color.WHITE);
            registerButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
            registerButton.setFocusPainted(false);
            panel.add(registerButton);

            otpButton.setBounds(265, 375, 130, 35);
            otpButton.setBackground(new Color(255, 193, 7));
            otpButton.setForeground(Color.BLACK);
            otpButton.setVisible(false);
            panel.add(otpButton);

            loginButton.addActionListener(e -> performLogin());
            registerButton.addActionListener(e -> toggleRegistrationMode());
            otpButton.addActionListener(e -> sendOtp());

            Timer animationTimer = new Timer(15, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (titleYOffset < 70) {
                        titleYOffset += 4;
                        panel.repaint();
                    } else {
                        ((Timer) e.getSource()).stop();
                    }
                }
            });
            animationTimer.start();
        }

        private void toggleRegistrationMode() {
            registrationMode = !registrationMode;
            emailField.setVisible(registrationMode);
            phoneField.setVisible(registrationMode);
            otpField.setVisible(registrationMode);
            otpButton.setVisible(registrationMode);
            Component[] components = panel.getComponents();
            for (Component component : components) {
                if (component instanceof JLabel label) {
                    String text = label.getText();
                    if ("Email:".equals(text) || "Phone:".equals(text)) {
                        label.setVisible(registrationMode);
                    }
                }
            }
            loginButton.setText(registrationMode ? "Create Account" : "Login");
            registerButton.setText(registrationMode ? "Back to Login" : "Create New Account");
            if (registrationMode) {
                userField.setText("");
                passField.setText("");
                emailField.setText("");
                phoneField.setText("");
                otpField.setText("");
                JOptionPane.showMessageDialog(this, "New users must enter email, phone, password, and OTP verification.", "Registration", JOptionPane.INFORMATION_MESSAGE);
            }
            panel.repaint();
        }

        private void sendOtp() {
            String email = emailField.getText().trim();
            if (email.isEmpty() || !email.contains("@")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "OTP Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            pendingEmail = email;
            DatabaseManager.sendOtp(email);
            JOptionPane.showMessageDialog(this, "OTP sent to " + email + " (simulated in current environment).", "OTP Sent", JOptionPane.INFORMATION_MESSAGE);
        }

        private void performLogin() {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword()).trim();

            if (registrationMode) {
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String otp = otpField.getText().trim();
                if (email.isEmpty() || phone.isEmpty() || password.isEmpty() || otp.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all fields and enter the OTP.", "Registration Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (!DatabaseManager.verifyOtp(email, otp)) {
                    JOptionPane.showMessageDialog(this, "Invalid or expired OTP.", "OTP Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                boolean registered = DatabaseManager.registerUser(username, password, email, phone);
                if (registered) {
                    JOptionPane.showMessageDialog(this, "Account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    registrationMode = false;
                    emailField.setVisible(false);
                    phoneField.setVisible(false);
                    otpField.setVisible(false);
                    otpButton.setVisible(false);
                    Component[] components = panel.getComponents();
                    for (Component component : components) {
                        if (component instanceof JLabel label) {
                            String text = label.getText();
                            if ("Email:".equals(text) || "Phone:".equals(text)) {
                                label.setVisible(false);
                            }
                        }
                    }
                    loginButton.setText("Login");
                    registerButton.setText("Create New Account");
                    panel.repaint();
                } else {
                    JOptionPane.showMessageDialog(this, "Registration failed. Username may already exist.", "Registration Error", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }

            if (DatabaseManager.validateUser(username, password)) {
                Timer exitTimer = new Timer(10, new ActionListener() {
                    private float opacity = 1.0f;

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        opacity -= 0.05f;
                        if (opacity <= 0.0f) {
                            ((Timer) e.getSource()).stop();
                            dispose();
                            new DashboardFrame().setVisible(true);
                        } else {
                            setOpacity(opacity);
                        }
                    }
                });
                exitTimer.start();
            } else {
                JOptionPane.showMessageDialog(this, "Access Denied: Invalid Credentials.", "Auth Failure", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    static class DashboardFrame extends JFrame {
        private final JComboBox<String> subjectCombo;
        private final JTextField totalMarksField;
        private final JTextArea outputArea;
        private final JButton generateBtn;

        public DashboardFrame() {
            setTitle("Automated Exam Structuring Control Panel");
            setSize(750, 600);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JPanel controlPanel = new JPanel(new GridLayout(3, 2, 10, 15));
            controlPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            controlPanel.setBackground(new Color(240, 244, 248));

            controlPanel.add(new JLabel("Target Discipline / Subject:"));
            subjectCombo = new JComboBox<>(new String[]{"Java", "Python", "Operating Systems", "Data Structures"});
            controlPanel.add(subjectCombo);

            controlPanel.add(new JLabel("Required Total Marks Weightage:"));
            totalMarksField = new JTextField("30");
            controlPanel.add(totalMarksField);

            generateBtn = new JButton("Compile Custom Question Paper");
            generateBtn.setBackground(new Color(46, 204, 113));
            generateBtn.setForeground(Color.WHITE);
            generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            controlPanel.add(generateBtn);

            outputArea = new JTextArea();
            outputArea.setFont(new Font("Consolas", Font.PLAIN, 13));
            outputArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(outputArea);
            scrollPane.setBorder(BorderFactory.createTitledBorder("Generated Output Document Layout"));

            setLayout(new BorderLayout());
            add(controlPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);

            generateBtn.addActionListener(e -> processGeneration());
        }

        private void processGeneration() {
            String selectedSubject = (String) subjectCombo.getSelectedItem();
            int targetMarks;

            try {
                targetMarks = Integer.parseInt(totalMarksField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please insert an integer scalar for evaluation metrics.", "Data Type Invalid", JOptionPane.WARNING_MESSAGE);
                return;
            }

            List<Question> pool = fetchQuestionsFromDatabase(selectedSubject);
            if (pool.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No data matches found in SQL pool.", "Empty Return Set", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            Collections.shuffle(pool);

            List<Question> examPaper = new ArrayList<>();
            int accruedMarks = 0;

            for (Question q : pool) {
                if (accruedMarks + q.marks <= targetMarks) {
                    examPaper.add(q);
                    accruedMarks += q.marks;
                }
                if (accruedMarks == targetMarks) break;
            }

            StringBuilder outputText = new StringBuilder();
            outputText.append("=================================================================\n");
            outputText.append("                UNIVERSITY EXAMINATION QUESTION DOCUMENT          \n");
            outputText.append("SUBJECT: ").append(selectedSubject.toUpperCase()).append("                       TOTAL TARGET MARKS: ").append(targetMarks).append("\n");
            outputText.append("COMPILED VALUATION METRIC SUMMARY: ").append(accruedMarks).append(" Marks Assembled\n");
            outputText.append("=================================================================\n\n");

            int index = 1;
            for (Question q : examPaper) {
                outputText.append("Q").append(index++).append(". [").append(q.marks).append(" Marks] [Complexity: ").append(q.difficulty).append("]\n");
                outputText.append("   ").append(q.text).append("\n\n");
            }

            if (accruedMarks < targetMarks) {
                outputText.append("--- [ALERT] Could not perfectly synthesize targeted marks due to pool limits ---");
            }

            outputArea.setText(outputText.toString());
        }

        private List<Question> fetchQuestionsFromDatabase(String subject) {
            List<Question> list = new ArrayList<>();
            String sql = "SELECT question_text, difficulty, marks FROM dbo.QuestionBank WHERE subject = ?";

            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, subject);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Question(
                                rs.getString("question_text"),
                                rs.getString("difficulty"),
                                rs.getInt("marks")
                        ));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }
    }

    static class Question {
        String text;
        String difficulty;
        int marks;

        public Question(String text, String difficulty, int marks) {
            this.text = text;
            this.difficulty = difficulty;
            this.marks = marks;
        }
    }
}
