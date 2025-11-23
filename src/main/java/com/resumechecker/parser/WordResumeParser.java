package com.resumechecker.parser;

import com.resumechecker.exception.FileProcessingException;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Parser for Word document resume files (DOC and DOCX) using Apache POI
 */
public class WordResumeParser implements ResumeParser {

    @Override
    public String parseResume(File file) throws FileProcessingException {
        String fileName = file.getName().toLowerCase();

        try {
            if (fileName.endsWith(".docx")) {
                return parseDocx(file);
            } else if (fileName.endsWith(".doc")) {
                return parseDoc(file);
            } else {
                throw new FileProcessingException("Unsupported Word file format: " + fileName);
            }
        } catch (IOException e) {
            throw new FileProcessingException("Error parsing Word file: " + file.getName(), e);
        }
    }

    /**
     * Parse DOCX file (Office 2007+)
     */
    private String parseDocx(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
                XWPFDocument document = new XWPFDocument(fis);
                XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        }
    }

    /**
     * Parse DOC file (Office 97-2003)
     */
    private String parseDoc(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
                HWPFDocument document = new HWPFDocument(fis);
                WordExtractor extractor = new WordExtractor(document)) {
            return extractor.getText();
        }
    }

    @Override
    public boolean supports(String fileExtension) {
        return "doc".equalsIgnoreCase(fileExtension) ||
                "docx".equalsIgnoreCase(fileExtension);
    }
}
