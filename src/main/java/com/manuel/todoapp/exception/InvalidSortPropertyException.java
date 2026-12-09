package com.manuel.todoapp.exception;

public class InvalidSortPropertyException extends RuntimeException {

    private final String property;

    public InvalidSortPropertyException(String property) {
        super("Invalid sort property '" + property + "'");
        this.property = property;
    }

    public String getProperty() {
        return property;
    }
}
