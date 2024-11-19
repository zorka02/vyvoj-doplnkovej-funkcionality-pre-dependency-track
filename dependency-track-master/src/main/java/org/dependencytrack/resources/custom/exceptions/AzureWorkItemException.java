package org.dependencytrack.resources.custom.exceptions;

public class AzureWorkItemException extends Exception {
    public AzureWorkItemException(String message) {
        super(message);
    }

    public AzureWorkItemException(String message, Throwable cause) {
        super(message, cause);
    }
}
