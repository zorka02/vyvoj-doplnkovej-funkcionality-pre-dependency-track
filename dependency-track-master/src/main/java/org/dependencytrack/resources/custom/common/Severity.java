package org.dependencytrack.resources.custom.common;

public enum Severity {

    CRITICAL(1, "1 - Critical"),
    HIGH(2, "2 - High"),
    MEDIUM(3, "3 - Medium"),
    LOW(4, "4 - Low"),
    UNASSIGNED(5, "Unassigned"),
    UNDEFINED(-1, "UNDEFINED");

    public final int severityValue;
    public final String severityString;

    Severity(int value, String severityString) {
        this.severityValue = value;
        this.severityString = severityString;
    }

    public static String getSeverityStringByInt(int severityValue) {
        for (Severity item : Severity.values()) {
            if (item.severityValue != -1 && item.severityValue == severityValue) {
                return item.severityString;
            }
        }
        return UNDEFINED.severityString;
    }

    public static Severity getSeverityByInt(int severityValue) {
        for (Severity item : Severity.values()) {
            if (item.severityValue != -1 && item.severityValue == severityValue) {
                return item;
            }
        }
        return UNDEFINED;
    }

    @Override
    public String toString() {
        return this.severityString;
    }
}
