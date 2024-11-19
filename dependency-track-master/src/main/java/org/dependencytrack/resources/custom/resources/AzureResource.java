package org.dependencytrack.resources.custom.resources;

import alpine.server.auth.PermissionRequired;
import alpine.server.resources.AlpineResource;

import jakarta.ws.rs.*;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.dependencytrack.auth.Permissions;
import org.dependencytrack.resources.custom.dataObjects.AnalysisObject;
import org.dependencytrack.resources.custom.common.FieldValuePair;
import org.dependencytrack.resources.custom.common.Severity;
import org.dependencytrack.resources.custom.common.ProjectOrganizationPair;
import org.dependencytrack.resources.custom.exceptions.ConnectionException;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


import static org.dependencytrack.resources.custom.core.AzureDevOpsWorkItemsService.createAzureDevOpsIssue;
import static org.dependencytrack.resources.custom.core.AzureDevOpsWorkItemsService.updateAzureDevOpsIssue;


/**
 * JAX-RS resources for creating Azure Devops issues.
 *
 * @author Juraj Molčan
 */
@Path("/custom/azure")
public class AzureResource extends AlpineResource {

    @POST
    @Path("/createBug")
    @Consumes(MediaType.APPLICATION_JSON)
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public Response createAzureBug(AnalysisObject analysisObject) {

        String workItem = "BUG_DT";
        String title = "Issue for vulnerability: '" + analysisObject.vulnerability() + "'";
        String description = "This issue refers to component '" + analysisObject.component() + "' for project " + analysisObject.project() + "'";

        List<FieldValuePair> fvList = getFieldValuePairs(analysisObject, title, description);

        try{
            ProjectOrganizationPair projectData = DatabaseResource.getProjectData(analysisObject.project());
            String pat = DatabaseResource.getAccessToken(analysisObject.username(),projectData.organization());

            createAzureDevOpsIssue(projectData.organization(), projectData.project(), pat, workItem, fvList);

        } catch (ConnectionException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }catch (SQLException e){
            return Response.status(Response.Status.EXPECTATION_FAILED).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Bug created successfully").build();
    }

    @POST
    @Path("/updateBug")
    @Consumes(MediaType.APPLICATION_JSON)
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public Response updateAzureBug(AnalysisObject analysisObject) {
        String title = "Issue for vulnerability: '" + analysisObject.vulnerability() + "'";
        String description = "This issue refers to component '" + analysisObject.component() + "' for project " + analysisObject.project() + "'";

        List<FieldValuePair> fmList = getFieldValuePairs(analysisObject, title, description);

        try{
            ProjectOrganizationPair projectData = DatabaseResource.getProjectData(analysisObject.project());
            String pat = DatabaseResource.getAccessToken(analysisObject.username(),projectData.organization());

            updateAzureDevOpsIssue(projectData.organization(), projectData.project(), pat, analysisObject.workItemID(), fmList);

        } catch (ConnectionException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }catch (SQLException e){
            return Response.status(Response.Status.EXPECTATION_FAILED).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Bug updated successfully").build();
    }

    private static List<FieldValuePair> getFieldValuePairs(AnalysisObject analysisObject, String title, String description) {

        String comment = analysisObject.comment();
        String details = analysisObject.analysisDetails();

        List<FieldValuePair> fieldValuePairList = new ArrayList<>();
        fieldValuePairList.add(new FieldValuePair("System.Title", title));
        fieldValuePairList.add(new FieldValuePair("System.Description", description));
        fieldValuePairList.add(new FieldValuePair("Microsoft.VSTS.Common.Severity", Severity.getSeverityStringByInt(1)));
        fieldValuePairList.add(new FieldValuePair("Custom.SeverityDT", analysisObject.severity()));
        fieldValuePairList.add(new FieldValuePair("Custom.CommentDT", comment));
        fieldValuePairList.add(new FieldValuePair("Custom.DetailsDT", details));
        fieldValuePairList.add(new FieldValuePair("Custom.CVSSVECTOR", analysisObject.cvssV3Vector()));

        return fieldValuePairList;
    }

}
