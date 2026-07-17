package com.autopaper.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class DatabaseConnection {
    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Properties properties = loadProperties();
        String jdbcUrl = properties.getProperty("jdbcUrl");
        String user = properties.getProperty("dbUser");
        String password = properties.getProperty("dbPassword");
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        return DriverManager.getConnection(jdbcUrl, user, password);
    }

    public static void initializeDatabase() throws SQLException, ClassNotFoundException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    IF OBJECT_ID(N'dbo.Users', N'U') IS NULL
                    BEGIN
                        CREATE TABLE dbo.Users (
                            username VARCHAR(50) PRIMARY KEY,
                            password VARCHAR(50) NOT NULL,
                            role VARCHAR(20) DEFAULT 'Teacher'
                        );
                    END
                    """);

            statement.executeUpdate("""
                    IF OBJECT_ID(N'dbo.QuestionBank', N'U') IS NULL
                    BEGIN
                        CREATE TABLE dbo.QuestionBank (
                            id INT IDENTITY(1,1) PRIMARY KEY,
                            subject VARCHAR(50) NOT NULL,
                            topic VARCHAR(50) NOT NULL,
                            question_text NVARCHAR(MAX) NOT NULL,
                            difficulty VARCHAR(10) CHECK (difficulty IN ('Easy', 'Medium', 'Hard')),
                            marks INT NOT NULL
                        );
                    END
                    """);

            statement.executeUpdate("""
                    IF NOT EXISTS (SELECT 1 FROM dbo.Users WHERE username = 'admin')
                    BEGIN
                        INSERT INTO dbo.Users (username, password, role)
                        VALUES ('admin', 'password123', 'Teacher');
                    END
                    """);

            statement.executeUpdate("""
                    IF NOT EXISTS (SELECT 1 FROM dbo.QuestionBank WHERE question_text = 'Explain the four pillars of Object-Oriented Programming.')
                    BEGIN
                        INSERT INTO dbo.QuestionBank (subject, topic, question_text, difficulty, marks)
                        VALUES ('Java', 'OOPs', 'Explain the four pillars of Object-Oriented Programming.', 'Medium', 10);

                        INSERT INTO dbo.QuestionBank (subject, topic, question_text, difficulty, marks)
                        VALUES ('Java', 'Basics', 'What is the difference between JDK, JRE, and JVM?', 'Easy', 5);

                        INSERT INTO dbo.QuestionBank (subject, topic, question_text, difficulty, marks)
                        VALUES ('Java', 'Threads', 'How do you create a deadlock condition in Java? Explain with code.', 'Hard', 15);

                        INSERT INTO dbo.QuestionBank (subject, topic, question_text, difficulty, marks)
                        VALUES ('Java', 'Collections', 'Compare HashMap and ConcurrentHashMap in terms of thread safety.', 'Hard', 10);
                    END
                    """);
        }
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not load db.properties", e);
        }
        return properties;
    }
}
