package org.dependencytrack.resources.custom.common;

public class FieldValuePair {

    private final String fieldName;
    private String fieldValue;

    public FieldValuePair(String fieldName, String fieldValue) {
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public String fieldName() {
        return fieldName;
    }

    public String fieldValue() {
        return fieldValue;
    }

    public void setFieldValue(String fieldValue) {
        this.fieldValue = fieldValue;
    }
}
