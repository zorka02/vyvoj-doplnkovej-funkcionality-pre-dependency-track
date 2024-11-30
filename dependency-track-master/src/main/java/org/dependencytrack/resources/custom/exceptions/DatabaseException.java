package org.dependencytrack.resources.custom.exceptions;

public class DatabaseException extends Exception {
    public DatabaseException(String message) {
        super(message);
    }
}
