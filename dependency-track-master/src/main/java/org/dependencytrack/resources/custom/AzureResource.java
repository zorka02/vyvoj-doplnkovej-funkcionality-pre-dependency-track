package org.dependencytrack.resources.custom;

import alpine.server.auth.AuthenticationNotRequired;
import alpine.server.resources.AlpineResource;

import jakarta.ws.rs.*;

import jakarta.ws.rs.core.Response;
import org.dependencytrack.resources.custom.common.FieldValueMapper;
import org.dependencytrack.resources.custom.common.Severity;
import org.dependencytrack.resources.custom.exceptions.ConnectionException;

import java.util.ArrayList;
import java.util.List;


import static org.dependencytrack.resources.custom.core.AzureDevopsIssueCreator.createAzureDevOpsIssue;


/**
 * JAX-RS resources for creating Azure Devops issues.
 *
 * @author Juraj Molčan
 */
@Path("/custom/azure")
public class AzureResource extends AlpineResource {

    @POST
    @Path("/createBug")
    @AuthenticationNotRequired
    public Response createAzureBug() {

        String workItem = "BUG_DT";
        String title = "Bug from Dependency Track with PAT from a file";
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

        // # Add your PAT
        String PAT = null;
        try{
            createAzureDevOpsIssue("jurajmolcan", "Test", PAT, workItem, fmList);
        } catch (ConnectionException e) {
            return Response.status(Response.Status.OK).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Bug created successfully").build();
    }

}
