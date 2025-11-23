package com.resumechecker.parser;

import com.resumechecker.exception.FileProcessingException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;

/**
 * Parser for PDF resume files using Apache PDFBox
 */
public class PDFResumeParser implements ResumeParser {

    @Override
    public String parseResume(File file) throws FileProcessingException {
        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            throw new FileProcessingException("Error parsing PDF file: " + file.getName(), e);
        }
    }

    @Override
    public boolean supports(String fileExtension) {
        return "pdf".equalsIgnoreCase(fileExtension);
    }
}
