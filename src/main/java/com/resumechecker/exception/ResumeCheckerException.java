package com.resumechecker.exception;

/**
 * Base exception class for Resume Checker application
 */
public class ResumeCheckerException extends Exception {

    public ResumeCheckerException() {
        super();
    }

    public ResumeCheckerException(String message) {
        super(message);
    }

    public ResumeCheckerException(String message, Throwable cause) {
        super(message, cause);
    }

    public ResumeCheckerException(Throwable cause) {
        super(cause);
    }
}
