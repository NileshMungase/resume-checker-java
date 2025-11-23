package com.resumechecker.parser;

import com.resumechecker.exception.FileProcessingException;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory class for creating appropriate resume parsers
 */
public class ResumeParserFactory {

    private static final List<ResumeParser> parsers = new ArrayList<>();

    static {
        // Register all available parsers
        parsers.add(new TextResumeParser());
        parsers.add(new PDFResumeParser());
        parsers.add(new WordResumeParser());
    }

    /**
     * Get appropriate parser for the given file
     */
    public static ResumeParser getParser(File file) throws FileProcessingException {
        String fileName = file.getName();
        String extension = getFileExtension(fileName);

        for (ResumeParser parser : parsers) {
            if (parser.supports(extension)) {
                return parser;
            }
        }

        throw new FileProcessingException("No parser available for file type: " + extension);
    }

    /**
     * Get appropriate parser for the given file extension
     */
    public static ResumeParser getParser(String fileExtension) throws FileProcessingException {
        for (ResumeParser parser : parsers) {
            if (parser.supports(fileExtension)) {
                return parser;
            }
        }

        throw new FileProcessingException("No parser available for file type: " + fileExtension);
    }

    /**
     * Parse resume file and return text content
     */
    public static String parseResume(File file) throws FileProcessingException {
        ResumeParser parser = getParser(file);
        return parser.parseResume(file);
    }

    /**
     * Check if file type is supported
     */
    public static boolean isSupported(String fileExtension) {
        for (ResumeParser parser : parsers) {
            if (parser.supports(fileExtension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get file extension from filename
     */
    private static String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }

        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }
}
