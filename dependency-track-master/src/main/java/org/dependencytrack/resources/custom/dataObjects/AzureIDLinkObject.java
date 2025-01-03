package org.dependencytrack.resources.custom.dataObjects;

import com.fasterxml.jackson.annotation.JsonCreator;

public record AzureIDLinkObject(
        String azureURL,
        int azureID){

    @JsonCreator
    public AzureIDLinkObject(String azureURL, int azureID) {
        this.azureURL = azureURL;
        this.azureID = azureID;
    }
}
