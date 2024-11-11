package org.dependencytrack.resources.custom;

import alpine.server.resources.AlpineResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.dependencytrack.resources.custom.common.FieldValueMapper;
import org.dependencytrack.resources.custom.common.Severity;
import us.springett.cvss.Score;

import java.util.ArrayList;
import java.util.List;


import static org.dependencytrack.resources.custom.core.AzureDevopsIssueCreator.createAzureDevOpsIssue;


/**
 * JAX-RS resources for creating Azure Devops issues.
 *
 * @author Juraj Molčan
 */
@Path("/custom/azure")
@Tag(name = "azure")
public class AzureResource extends AlpineResource {

    @GET
    @Path("/createBug")
    @Operation(summary = "Creates a Azure devops issue")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "The Azure Devops issue",
                    content = @Content(schema = @Schema(implementation = Score.class))
            ),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public Response createAzureBug() {

        String workItem = "BUG_DT";
        String title = "Test bug from Dependency Track";
        String description = "This Bug was created by Dependency Track with code written in java";
        String comment = "Comment related to assessment made in Dependency track";
        String details = "Details necessary to for making a new assessment";
        String CVSSValue = "CVSS:3.0/AV:L/AC:H/PR:H/UI:R/S:C/C:L/I:L/A:H";

        List<FieldValueMapper> fmList = new ArrayList<>();
        fmList.add(new FieldValueMapper("System.Title", title));
        fmList.add(new FieldValueMapper("System.Description", description));
        fmList.add(new FieldValueMapper("Microsoft.VSTS.Common.Severity", Severity.getSeverityStringByInt(1)));
        fmList.add(new FieldValueMapper("Custom.SeverityDT", Severity.UNDEFINED.toString()));
        fmList.add(new FieldValueMapper("Custom.CommentDT", comment));
        fmList.add(new FieldValueMapper("Custom.DetailsDT", details));
        fmList.add(new FieldValueMapper("Custom.CVSSVECTOR", CVSSValue));

        createAzureDevOpsIssue("jurajmolcan","Test","g544qgilh6xdmiw6ltifiidmhrk7vutz2oys5nagisztxxwp4cya",workItem,fmList);

        return Response.ok("Pohoda").build();
    }



}
