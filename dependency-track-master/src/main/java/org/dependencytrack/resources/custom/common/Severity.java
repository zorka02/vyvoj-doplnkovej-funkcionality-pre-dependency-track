package org.dependencytrack.resources.custom.common;

public enum Severity {

    CRITICAL("Critical", "1 - Critical"),
    HIGH( "High", "2 - High"),
    MEDIUM( "Medium", "3 - Medium"),
    LOW( "Low", "4 - Low"),
    UNASSIGNED( "Unassigned", "5 - Unassigned");

    public final String AzureSeverityString;
    public final String DTseverityString;

    Severity(String DTseverityString, String AzureSeverityString) {
        this.DTseverityString = DTseverityString;
        this.AzureSeverityString = AzureSeverityString;
    }

    public static String getAzureSeverityFromDTSeverity(String DTSeverityValue) {
        if(DTSeverityValue.isEmpty()) return UNASSIGNED.AzureSeverityString;

        for (Severity item : Severity.values()) {
            if (item.DTseverityString.equalsIgnoreCase(DTSeverityValue)) {
                return item.AzureSeverityString;
            }
        }
        return UNASSIGNED.AzureSeverityString;
    }

    @Override
    public String toString() {
        return this.AzureSeverityString;
    }
}
