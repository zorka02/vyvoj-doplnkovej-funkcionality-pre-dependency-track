
package org.dependencytrack.resources.custom.dataObjects;
import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
public record ProjectData(
        @NotNull @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", message = "The project must be a valid 36 character UUID") String UUID,
        @NotNull String baseURL,
        @NotNull String workItemName,
        @NotNull @Pattern(regexp = "^[a-zA-Z0-9čČďĎéÉíÍľĽňŇóÓôÔŕŔšŠťŤžŽúÚýÝäÄöÖüÜ]{1,50}$", message = "Project name must be a valid combination of english and slovak characters up to 50 symbols") String azureAlias,
        @NotNull @Pattern(regexp = "^[a-zA-Z0-9]{1,50}$", message = "Organization must be a valid combination of english characters up to 50 symbols") String organization,
        @Pattern(regexp = "^[a-zA-Z:]+", message = "Prefix must only contain english characters and or :") String prefix,
        @Pattern(regexp = "^[a-zA-Z]+(,[a-zA-Z]+)*", message = "Tags must only contain english characters and commas") String tags,
        boolean useApi
) {
    @JsonCreator
    public ProjectData(String UUID,String baseURL, String workItemName, String azureAlias, String organization, String prefix, String tags, boolean useApi) {
        this.UUID = UUID;
        this.baseURL = baseURL;
        this.workItemName = workItemName;
        this.azureAlias = azureAlias;
        this.organization = organization;
        this.prefix = prefix;
        this.tags = tags;
        this.useApi = useApi;
    }
}
