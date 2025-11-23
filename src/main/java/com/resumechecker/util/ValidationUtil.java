package com.resumechecker.util;

import com.resumechecker.exception.ValidationException;

import java.util.regex.Pattern;

/**
 * Utility class for input validation
 */
public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validate username format
     */
    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * Validate that string is not null or empty
     */
    public static boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }

    /**
     * Validate user registration input
     */
    public static void validateRegistration(String username, String email,
            String password, String fullName)
            throws ValidationException {

        if (!isNotEmpty(username)) {
            throw new ValidationException("Username is required");
        }

        if (!isValidUsername(username)) {
            throw new ValidationException(
                    "Username must be 3-20 characters and contain only letters, numbers, and underscores");
        }

        if (!isNotEmpty(email)) {
            throw new ValidationException("Email is required");
        }

        if (!isValidEmail(email)) {
            throw new ValidationException("Invalid email format");
        }

        if (!isNotEmpty(password)) {
            throw new ValidationException("Password is required");
        }

        if (!PasswordUtil.isPasswordStrong(password)) {
            throw new ValidationException(PasswordUtil.getPasswordStrengthMessage(password));
        }

        if (!isNotEmpty(fullName)) {
            throw new ValidationException("Full name is required");
        }
    }

    /**
     * Validate login input
     */
    public static void validateLogin(String username, String password)
            throws ValidationException {

        if (!isNotEmpty(username)) {
            throw new ValidationException("Username is required");
        }

        if (!isNotEmpty(password)) {
            throw new ValidationException("Password is required");
        }
    }

    /**
     * Validate file extension
     */
    public static boolean isValidFileExtension(String fileName, String[] allowedExtensions) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }

        String extension = getFileExtension(fileName);
        for (String allowed : allowedExtensions) {
            if (extension.equalsIgnoreCase(allowed)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get file extension from filename
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }

        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }

    /**
     * Sanitize filename to prevent path traversal
     */
    public static String sanitizeFileName(String fileName) {
        if (fileName == null) {
            return "";
        }

        // Remove path separators and special characters
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
