package org.dependencytrack.resources.custom.resources;

import alpine.server.auth.PermissionRequired;
import alpine.server.resources.AlpineResource;

import jakarta.ws.rs.*;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.dependencytrack.auth.Permissions;
import org.dependencytrack.resources.custom.common.ProjectOrganizationPair;
import org.dependencytrack.resources.custom.dataObjects.AnalysisObjectOriginal;
import org.dependencytrack.resources.custom.common.FieldValuePair;
import org.dependencytrack.resources.custom.common.Severity;
import org.dependencytrack.resources.custom.dataObjects.AnalysisObject;
import org.dependencytrack.resources.custom.exceptions.AzureWorkItemException;
import org.dependencytrack.resources.custom.exceptions.ConnectionException;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


import static org.dependencytrack.resources.custom.core.AzureDevOpsWorkItemsService.createAzureDevOpsIssue;
import static org.dependencytrack.resources.custom.core.AzureDevOpsWorkItemsService.updateAzureDevOpsIssue;
import static org.dependencytrack.resources.custom.core.AzureDevOpsWorkItemsService.getWorkItemID;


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
    public Response azureBugManager(AnalysisObjectOriginal analysisObject) {

        String title = "Issue for vulnerability: '" + analysisObject.vulnerability() + "'";
        String description = "This issue refers to component '" + analysisObject.component() + "' for project " + analysisObject.project() + "'";

        List<FieldValuePair> fvList = getFieldValuePairsOriginal(analysisObject, title, description);
        try {

            ProjectOrganizationPair projectData = DatabaseResource.getProjectData(analysisObject.project());

            String pat = DatabaseResource.getAccessToken(analysisObject.username(), projectData.organization());
            int workItemID = getWorkItemID(projectData.organization(), projectData.project(), pat, title);

            if(workItemID == -1) return createAzureBug(fvList, projectData, pat);
            else return updateAzureBug(fvList, projectData, pat, Integer.toString(workItemID));

        }catch (SQLException e){
            return Response.status(Response.Status.EXPECTATION_FAILED).entity(e.getMessage()).build();
        } catch (ConnectionException | AzureWorkItemException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }


    public Response createAzureBug(List<FieldValuePair> fvList, ProjectOrganizationPair projectOrganizationPair, String pat) {

        String workItem = "BUG_DT";

        try{
            createAzureDevOpsIssue(projectOrganizationPair.organization(), projectOrganizationPair.project(), pat, workItem, fvList);
        } catch (ConnectionException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Bug created successfully").build();
    }

    public Response updateAzureBug(List<FieldValuePair> fvList, ProjectOrganizationPair projectOrganizationPair, String pat, String workItemID) {

        try{
            updateAzureDevOpsIssue(projectOrganizationPair.organization(), projectOrganizationPair.project(), pat, workItemID, fvList);
        } catch (ConnectionException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Bug updated successfully").build();
    }

    private static List<FieldValuePair> getFieldValuePairsOriginal(AnalysisObjectOriginal analysisObject, String title, String description) {

        String comment = analysisObject.comment();
        String details = analysisObject.analysisDetails();
        String severity = Severity.getAzureSeverityFromDTSeverity(analysisObject.severity());

        List<FieldValuePair> fieldValuePairList = new ArrayList<>();
        fieldValuePairList.add(new FieldValuePair("System.Title", title));
        fieldValuePairList.add(new FieldValuePair("System.Description", description));
        fieldValuePairList.add(new FieldValuePair("Microsoft.VSTS.Common.Severity", severity));
        fieldValuePairList.add(new FieldValuePair("Custom.SeverityDT", analysisObject.severity()));
        fieldValuePairList.add(new FieldValuePair("Custom.CommentDT", comment));
        fieldValuePairList.add(new FieldValuePair("Custom.DetailsDT", details + "<br><br> " + buildReproStepsTable("soruce",analysisObject.project(),analysisObject.component(),"1.0",analysisObject.vulnerability(),"1.0",details)));
        fieldValuePairList.add(new FieldValuePair("Custom.CVSSVECTOR", analysisObject.cvssV3Vector()));

        return fieldValuePairList;
    }

    private static List<FieldValuePair> getFieldValuePairs(AnalysisObject analysisObject, String workItemTitle, String description) {

        String title = analysisObject.prefix() + ": " + workItemTitle;
        String comment = analysisObject.comment();
        String details = analysisObject.analysisDetails();
        String severity = Severity.getAzureSeverityFromDTSeverity(analysisObject.severity());

        String reproSteps = analysisObject.reproSteps() == null ? "Repro steps was not set" : analysisObject.reproSteps();
        String priority  = analysisObject.priority() == null ? "-1" : analysisObject.priority();
        String size = analysisObject.size() == null ? "1" : analysisObject.size();

        List<FieldValuePair> fieldValuePairList = new ArrayList<>();
        // Default fields
        fieldValuePairList.add(new FieldValuePair("System.Title", title));
        fieldValuePairList.add(new FieldValuePair("System.Description", description));

        // Common Microsoft fields
        fieldValuePairList.add(new FieldValuePair("Microsoft.VSTS.Common.Severity", severity));
        fieldValuePairList.add(new FieldValuePair("Microsoft.VSTS.Common.Priority", priority));
        fieldValuePairList.add(new FieldValuePair("Microsoft.VSTS.Common.Scheduling.Size", size));

        // Custom fields
        fieldValuePairList.add(new FieldValuePair("Custom.REPRO_STEPS", reproSteps));
        fieldValuePairList.add(new FieldValuePair("Custom.BUG_ANALYSIS", comment));

        return fieldValuePairList;
    }

    private static String buildReproStepsTable(String source, String project, String component, String version, String CVE, String BaseScore, String investigation){
        List<String> headerFields = getHeaderFields();
        List<String> dataFields = getDataFields(source,project,component,version,CVE,BaseScore,investigation);

        StringBuilder table = new StringBuilder("<table style='border-collapse: collapse;'>\n");

        // Table header
        table.append("\t<tr>\n");
        for (String fieldText : headerFields) {
            table.append(createHeaderCell(fieldText));
        }
        table.append("\t</tr>\n");

        // Table Data
        table.append("\t<tr>\n");
        for (String fieldText : dataFields) {
            table.append(createDataCell(fieldText));
        }
        table.append("\t</tr>\n");

        table.append("</table>");
        return table.toString();
    }

    private static String createHeaderCell(String headerText){
        String headerStyle = "\t\t<th style='background:#2972B8; color:white; padding:10px; border:1px solid lightgray; border-collapse:collapse;'>";

        return headerStyle + headerText + "</th>\n";
    }

    private static String createDataCell(String dataText){
        String dataStyle = "\t\t<td style='padding:5px; border:1px solid lightgray; border-collapse:collapse;'>";
        return dataStyle + dataText + "</td>\n";
    }

    private static List<String> getDataFields(String source, String project, String component, String version, String CVE, String BaseScore, String investigation){
        List<String> dataFields = new ArrayList<>();

        dataFields.add(new Date().toString());
        dataFields.add(source);
        dataFields.add(project);
        dataFields.add(component);
        dataFields.add(version);
        dataFields.add(CVE);
        dataFields.add(BaseScore);
        dataFields.add(investigation);

        return dataFields;
    }

    private static List<String> getHeaderFields(){
        List<String> headerFields = new ArrayList<>();

        headerFields.add("Notification Settings");
        headerFields.add("Source");
        headerFields.add("Device/Project");
        headerFields.add("Component");
        headerFields.add("Current Version");
        headerFields.add("CVE (NVD link)");
        headerFields.add("Base Score (NVD)");
        headerFields.add("Investigation");

        return headerFields;
    }
}
