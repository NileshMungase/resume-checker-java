package com.resumechecker.exception;

/**
 * Exception thrown when file operations fail
 */
public class FileProcessingException extends ResumeCheckerException {

    public FileProcessingException() {
        super();
    }

    public FileProcessingException(String message) {
        super(message);
    }

    public FileProcessingException(String message, Throwable cause) {
        super(message, cause);
    }

    public FileProcessingException(Throwable cause) {
        super(cause);
    }
}
