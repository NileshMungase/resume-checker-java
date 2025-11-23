package com.resumechecker.parser;

import com.resumechecker.exception.FileProcessingException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * Parser for plain text resume files
 */
public class TextResumeParser implements ResumeParser {

    @Override
    public String parseResume(File file) throws FileProcessingException {
        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        } catch (IOException e) {
            throw new FileProcessingException("Error parsing text file: " + file.getName(), e);
        }

        return content.toString();
    }

    @Override
    public boolean supports(String fileExtension) {
        return "txt".equalsIgnoreCase(fileExtension);
    }
}
