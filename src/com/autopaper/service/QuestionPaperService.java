package com.autopaper.service;

public class QuestionPaperService {
    public String generatePaper(String subject, String difficulty, int totalMarks) {
        StringBuilder builder = new StringBuilder();
        builder.append("Automatic Question Paper\n");
        builder.append("Subject: ").append(subject).append("\n");
        builder.append("Difficulty: ").append(difficulty).append("\n");
        builder.append("Total Marks: ").append(totalMarks).append("\n\n");
        builder.append("Section A - Short Answer (10 marks)\n");
        builder.append("1. Define the key concepts of ").append(subject).append(".\n");
        builder.append("2. Explain one real-world application of ").append(subject).append(".\n\n");
        builder.append("Section B - Long Answer (20 marks)\n");
        builder.append("3. Compare and contrast the main theories related to ").append(subject).append(".\n");
        builder.append("4. Discuss the importance of practical implementation in ").append(subject).append(".\n");
        return builder.toString();
    }
}
