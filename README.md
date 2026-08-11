# Automatic Question Paper Generation (Java)

![Uploading Screenshot 2026-08-12 002236.png…]()
























This project is a Java Swing desktop application for generating question papers with:
- animated login screen
- SQL Server database connection
- basic authentication and dashboard
- sample question paper generation

## Folder Structure
- src/com/autopaper/Main.java
- src/com/autopaper/ui/LoginFrame.java
- src/com/autopaper/ui/DashboardFrame.java
- src/com/autopaper/service/AuthService.java
- src/com/autopaper/service/QuestionPaperService.java
- src/com/autopaper/db/DatabaseConnection.java
- src/db.properties

## SQL Server Setup
Create a database named `AutoQuestionPaperDB` and a user table will be created automatically by the application.

If you want to initialize it manually, run:

```sql
CREATE DATABASE AutoQuestionPaperDB;
GO
USE AutoQuestionPaperDB;
GO
CREATE TABLE dbo.users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(100) NOT NULL UNIQUE,
    password_hash NVARCHAR(128) NOT NULL,
    role NVARCHAR(50) NOT NULL DEFAULT 'teacher'
);
GO
INSERT INTO dbo.users (username, password_hash, role)
VALUES ('admin', '21232f297a57a5a743894a0e4a801fc3', 'admin');
```

## JDBC Driver
Download the Microsoft JDBC Driver for SQL Server and place the JAR in the project `lib` folder.

Example:
- `mssql-jdbc-12.x.x.jre8.jar`

## Compile and Run
```bash
javac -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out;lib/*" com.autopaper.Main
```

## Notes
Update [src/db.properties](src/db.properties) with your SQL Server host, username, and password before running.
