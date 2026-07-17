package com.autopaper.ui;

import com.autopaper.model.User;
import com.autopaper.service.AuthService;
import com.autopaper.service.QuestionPaperService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public LoginFrame() {
        setTitle("Automatic Question Paper Generator");
        setSize(950, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 950, 620, 32, 32));
        getContentPane().setBackground(new Color(16, 24, 40));
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));
        JLabel title = new JLabel("Question Paper Hub");
        title.setFont(new Font("Segoe UI", Font.BOLD, 34));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Create, store, and manage question papers automatically.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(180, 200, 220));
        left.add(title);
        left.add(Box.createVerticalStrut(14));
        left.add(subtitle);
        left.add(Box.createVerticalStrut(28));

        JLabel illustration = new JLabel("📚");
        illustration.setFont(new Font("Segoe UI", Font.PLAIN, 120));
        illustration.setForeground(new Color(255, 255, 255));
        left.add(illustration);
        left.add(Box.createVerticalStrut(20));
        JLabel hint = new JLabel("Secure login with animation-driven experience.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        hint.setForeground(new Color(160, 180, 200));
        left.add(hint);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new GridBagLayout());
        JPanel card = new JPanel();
        card.setLayout(new GridBagLayout());
        card.setBackground(new Color(255, 255, 255, 235));
        card.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        card.setPreferredSize(new Dimension(330, 420));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        JLabel loginTitle = new JLabel("Welcome Back");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        card.add(loginTitle, c);

        c.gridy = 1;
        JLabel sub = new JLabel("Sign in to generate papers");
        sub.setForeground(new Color(100, 100, 100));
        card.add(sub, c);

        c.gridy = 2;
        c.insets = new Insets(18, 8, 8, 8);
        card.add(new JLabel("Username"), c);

        c.gridy = 3;
        usernameField.setPreferredSize(new Dimension(260, 36));
        usernameField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        card.add(usernameField, c);

        c.gridy = 4;
        card.add(new JLabel("Password"), c);

        c.gridy = 5;
        passwordField.setPreferredSize(new Dimension(260, 36));
        passwordField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        card.add(passwordField, c);

        c.gridy = 6;
        c.insets = new Insets(18, 8, 8, 8);
        JButton login = new JButton("Login");
        login.setPreferredSize(new Dimension(260, 44));
        login.setBackground(new Color(35, 120, 219));
        login.setForeground(Color.WHITE);
        login.setFocusPainted(false);
        login.addActionListener((ActionEvent e) -> handleLogin());
        card.add(login, c);

        c.gridy = 7;
        JButton close = new JButton("Close");
        close.setPreferredSize(new Dimension(260, 44));
        close.setBackground(new Color(240, 240, 240));
        close.addActionListener(e -> dispose());
        card.add(close, c);

        right.add(card);
        content.add(left, BorderLayout.WEST);
        content.add(right, BorderLayout.CENTER);
        setContentPane(content);

        Timer timer = new Timer(16, event -> {
            Point p = getLocation();
            setLocation(p.x, p.y + (p.y < 30 ? 1 : 0));
        });
        timer.start();
    }

    private void handleLogin() {
        User user = AuthService.authenticate(usernameField.getText(), new String(passwordField.getPassword()));
        if (user != null) {
            JOptionPane.showMessageDialog(this, "Welcome " + user.getUsername() + "!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            openDashboard(user);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openDashboard(User user) {
        SwingUtilities.invokeLater(() -> {
            this.dispose();
            new DashboardFrame(user).setVisible(true);
        });
    }
}
