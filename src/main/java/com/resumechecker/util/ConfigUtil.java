package com.resumechecker.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration utility for loading application properties
 */
public class ConfigUtil {
    private static ConfigUtil instance;
    private Properties properties;

    private ConfigUtil() {
        properties = new Properties();
        loadProperties();
    }

    /**
     * Get singleton instance
     */
    public static synchronized ConfigUtil getInstance() {
        if (instance == null) {
            instance = new ConfigUtil();
        }
        return instance;
    }

    /**
     * Load properties from configuration file
     */
    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.err.println("Error loading configuration: " + e.getMessage());
        }
    }

    /**
     * Get property value
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Get property value with default
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Get upload directory path
     */
    public String getUploadDirectory() {
        String uploadDir = getProperty("upload.directory", "uploads/resumes");
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return uploadDir;
    }

    /**
     * Get max file size for uploads
     */
    public long getMaxFileSize() {
        String maxSize = getProperty("upload.maxFileSize", "10485760");
        try {
            return Long.parseLong(maxSize);
        } catch (NumberFormatException e) {
            return 10485760L; // 10MB default
        }
    }

    /**
     * Get allowed file extensions
     */
    public String[] getAllowedExtensions() {
        String extensions = getProperty("upload.allowedExtensions", "pdf,doc,docx,txt");
        return extensions.split(",");
    }

    /**
     * Get application name
     */
    public String getAppName() {
        return getProperty("app.name", "Resume Checker");
    }

    /**
     * Get application version
     */
    public String getAppVersion() {
        return getProperty("app.version", "1.0.0");
    }
}
