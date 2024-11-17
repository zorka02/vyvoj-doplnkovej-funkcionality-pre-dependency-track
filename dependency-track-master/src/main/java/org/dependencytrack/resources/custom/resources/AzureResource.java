package org.dependencytrack.resources.custom.resources;

import alpine.server.auth.PermissionRequired;
import alpine.server.resources.AlpineResource;

import jakarta.ws.rs.*;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.dependencytrack.auth.Permissions;
import org.dependencytrack.resources.custom.dataObjects.AnalysisObject;
import org.dependencytrack.resources.custom.common.FieldValueMapper;
import org.dependencytrack.resources.custom.common.Severity;
import org.dependencytrack.resources.custom.dataObjects.Data;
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

        List<FieldValueMapper> fmList = getFieldValueMappers(analysisObject, title, description);

        try{
            Data data = DatabaseResource.getDataObject(analysisObject.username(), analysisObject.project());
            createAzureDevOpsIssue(data.organization(), data.project(), data.pat(), workItem, fmList);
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

        List<FieldValueMapper> fmList = getFieldValueMappers(analysisObject, title, description);

        try{
            Data data = DatabaseResource.getDataObject(analysisObject.username(), analysisObject.project());
            updateAzureDevOpsIssue(data.organization(), data.project(), data.pat(), analysisObject.workItemID(), fmList);
        } catch (ConnectionException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }catch (SQLException e){
            return Response.status(Response.Status.EXPECTATION_FAILED).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Bug created successfully").build();
    }

    private static List<FieldValueMapper> getFieldValueMappers(AnalysisObject analysisObject, String title, String description) {

        String comment = analysisObject.comment();
        String details = analysisObject.analysisDetails();

        List<FieldValueMapper> fmList = new ArrayList<>();
        fmList.add(new FieldValueMapper("System.Title", title));
        fmList.add(new FieldValueMapper("System.Description", description));
        fmList.add(new FieldValueMapper("Microsoft.VSTS.Common.Severity", Severity.getSeverityStringByInt(1)));
        fmList.add(new FieldValueMapper("Custom.SeverityDT", analysisObject.severity()));
        fmList.add(new FieldValueMapper("Custom.CommentDT", comment));
        fmList.add(new FieldValueMapper("Custom.DetailsDT", details));
        fmList.add(new FieldValueMapper("Custom.CVSSVECTOR", analysisObject.cvssV3Vector()));

        return fmList;
    }

}
