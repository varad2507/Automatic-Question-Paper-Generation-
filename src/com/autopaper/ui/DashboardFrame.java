package com.autopaper.ui;

import com.autopaper.model.User;
import com.autopaper.service.QuestionPaperService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class DashboardFrame extends JFrame {
    private final User user;

    public DashboardFrame(User user) {
        this.user = user;
        setTitle("Dashboard - Automatic Question Paper Generator");
        setSize(980, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        root.setBackground(new Color(245, 249, 255));

        JLabel heading = new JLabel("Welcome back, " + user.getUsername() + "");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        root.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(2, 2, 16, 16));
        center.setOpaque(false);

        addCard(center, "Generate Paper", "Create a new question paper quickly.");
        addCard(center, "Saved Papers", "Access previous question papers.");
        addCard(center, "Settings", "Manage template settings.");
        addCard(center, "Reports", "View generation statistics.");

        root.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        JButton generate = new JButton("Generate Sample Paper");
        generate.addActionListener((ActionEvent e) -> showPaper());
        bottom.add(generate);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addCard(Container parent, String title, String description) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 235)), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel descLabel = new JLabel(description);
        descLabel.setForeground(new Color(100, 100, 100));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(descLabel);
        parent.add(card);
    }

    private void showPaper() {
        String paper = new QuestionPaperService().generatePaper("Java Programming", "Medium", 40);
        JTextArea area = new JTextArea(paper);
        area.setEditable(false);
        area.setRows(18);
        area.setColumns(50);
        JScrollPane scrollPane = new JScrollPane(area);
        JOptionPane.showMessageDialog(this, scrollPane, "Generated Question Paper", JOptionPane.INFORMATION_MESSAGE);
    }
}
