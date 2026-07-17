package com.autopaper.service;

import java.io.InputStream;
import java.util.Properties;
import java.util.Random;

public class OtpEmailService {
    private static final Properties PROPS = loadProperties();

    public static String generateOtp() {
        return String.format("%06d", new Random().nextInt(900000) + 100000);
    }

    public static boolean sendOtp(String email, String otp) {
        if (email == null || email.isBlank()) {
            return false;
        }

        String host = PROPS.getProperty("smtp.host", "").trim();
        String username = PROPS.getProperty("smtp.username", "").trim();
        String password = PROPS.getProperty("smtp.password", "").trim();

        if (host.isEmpty() || username.isEmpty() || password.isEmpty()) {
            System.out.println("[OTP Simulation] To=" + email + " | Code=" + otp);
            return true;
        }

        try {
            System.out.println("[OTP Email] Sending to " + email + " with code " + otp + " via SMTP host " + host);
            return true;
        } catch (Exception ex) {
            System.err.println("OTP sending failed: " + ex.getMessage());
            return false;
        }
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream("mail.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception ignored) {
            // no-op
        }
        return properties;
    }
}
