package org.dependencytrack.resources.custom.dataObjects;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record WorkItemObject(
        @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", message = "The project must be a valid 36 character UUID") String projectUUID,
        @NotNull @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", message = "The component must be a valid 36 character UUID") String component,
        @NotNull @Pattern(regexp = "^CVE- \\d{4}-\\d{4,7}$", message = "Vulnerability must be a valid CVE") String vulnerability) {


    @JsonCreator
    public WorkItemObject(
                          String projectUUID,
                          String component,
                          String vulnerability
                         ) {

        this.projectUUID = projectUUID;
        this.component = component;
        this.vulnerability = vulnerability;

    }


}