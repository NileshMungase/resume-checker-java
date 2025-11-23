package com.resumechecker.exception;

/**
 * Exception thrown when database operations fail
 */
public class DatabaseException extends ResumeCheckerException {

    public DatabaseException() {
        super();
    }

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    public DatabaseException(Throwable cause) {
        super(cause);
    }
}
