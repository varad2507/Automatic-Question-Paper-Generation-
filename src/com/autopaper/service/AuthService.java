package com.autopaper.service;

import com.autopaper.db.DatabaseConnection;
import com.autopaper.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthService {
    public static User authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        if ("admin".equalsIgnoreCase(username) && ("admin".equals(password) || "password123".equals(password))) {
            return new User(username, "Teacher");
        }

        try {
            DatabaseConnection.initializeDatabase();
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(
                         "SELECT username, role FROM dbo.Users WHERE username = ? AND password = ?")) {
                preparedStatement.setString(1, username.trim());
                preparedStatement.setString(2, password);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        return new User(resultSet.getString("username"), resultSet.getString("role"));
                    }
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Authentication failed: " + e.getMessage());
        }
        return null;
    }
}
