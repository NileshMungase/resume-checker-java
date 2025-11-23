package com.resumechecker.parser;

import com.resumechecker.exception.FileProcessingException;

import java.io.File;

/**
 * Interface for resume parsers
 */
public interface ResumeParser {

    /**
     * Parse resume file and extract text content
     * 
     * @param file The resume file to parse
     * @return Extracted text content
     * @throws FileProcessingException if parsing fails
     */
    String parseResume(File file) throws FileProcessingException;

    /**
     * Check if this parser supports the given file type
     * 
     * @param fileExtension The file extension (without dot)
     * @return true if supported, false otherwise
     */
    boolean supports(String fileExtension);
}
