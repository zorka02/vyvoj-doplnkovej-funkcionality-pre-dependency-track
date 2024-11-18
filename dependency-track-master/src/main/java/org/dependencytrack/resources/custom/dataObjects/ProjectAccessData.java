package org.dependencytrack.resources.custom.dataObjects;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ProjectAccessData(
        @NotNull @Pattern(regexp = "^[a-zA-Z0-9]{52}$", message = "Personal access token must be a valid 52 character string") String pat,
        @NotNull @Pattern(regexp = "^[a-zA-Z0-9čČďĎéÉíÍľĽňŇóÓôÔŕŔšŠťŤžŽúÚýÝäÄöÖüÜ]{1,50}$", message = "Project name must be a valid combination of latin and slovak characters up to 50 symbols") String project,
        @NotNull @Pattern(regexp = "^[a-zA-Z0-9]{1,50}$", message = "Organization must be a valid combination of latin characters up to 50 symbols") String organization) {

    @JsonCreator
    public ProjectAccessData(String pat, String project, String organization) {
        this.pat = pat;
        this.project = project;
        this.organization = organization;
    }

}