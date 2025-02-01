package org.dependencytrack.resources.custom.resources;

import alpine.server.auth.PermissionRequired;
import alpine.server.resources.AlpineResource;

import jakarta.ws.rs.*;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.dependencytrack.auth.Permissions;
import org.dependencytrack.resources.custom.common.FieldValuePair;
import org.dependencytrack.resources.custom.common.Severity;
import org.dependencytrack.resources.custom.dataObjects.AnalysisObject;
import org.dependencytrack.resources.custom.dataObjects.ProjectData;
import org.dependencytrack.resources.custom.dataObjects.WorkItemObject;
import org.dependencytrack.resources.custom.exceptions.AzureWorkItemException;
import org.dependencytrack.resources.custom.exceptions.ConnectionException;
import org.dependencytrack.resources.custom.exceptions.DatabaseException;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
    public Response azureBugManager(AnalysisObject analysisObject) {

        try {
            ProjectData projectData = DatabaseResource.getProjectInfo(analysisObject.projectUUID());
            if(projectData.azureAlias().isEmpty() || projectData.organization().isEmpty())
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("No associated organization and alias found").build();

            List<FieldValuePair> fvList = getFieldValuePairs(analysisObject);

            WorkItemObject workItemObject = new WorkItemObject(analysisObject.projectUUID(),analysisObject.component(),analysisObject.vulnerability(), analysisObject.cvssV3Vector(), null);
            String pat = DatabaseResource.getAccessToken(analysisObject.username(), projectData.organization());
            String baseURL = DatabaseResource.getProjectInfo(analysisObject.projectUUID()).baseURL();
            int workItemID = getWorkItemID(baseURL,projectData.organization(), projectData.azureAlias(), pat, workItemObject);

            if(workItemID == -1) return createAzureBug(workItemObject,fvList, projectData, pat);
            else return updateAzureBug(workItemObject,fvList, projectData, pat, workItemID);

        }catch (ConnectionException | DatabaseException | AzureWorkItemException e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }catch(Exception e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("R: " + e.getMessage()).build();

        }
    }


    public Response createAzureBug(WorkItemObject workItemObject,List<FieldValuePair> fvList, ProjectData projectData, String pat) {

        String workItem = projectData.workItemName() == null ? "BUG_DT" : projectData.workItemName();

        try{
            createAzureDevOpsIssue(workItemObject, projectData.baseURL(), projectData.organization(), projectData.azureAlias(), pat, workItem, fvList);
        } catch (ConnectionException | AzureWorkItemException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Work item created").build();
    }

    public Response updateAzureBug(WorkItemObject workItemObject,List<FieldValuePair> fvList, ProjectData projectData, String pat, Integer workItemID) {

        try{
            updateAzureDevOpsIssue(workItemObject, projectData.baseURL(), projectData.organization(), projectData.azureAlias(), pat, workItemID, fvList);
        } catch (ConnectionException | AzureWorkItemException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Work item updated").build();
    }


    private static List<FieldValuePair> getFieldValuePairs(AnalysisObject analysisObject) {

        String prefix = analysisObject.prefix() == null ? "" : analysisObject.prefix().replace("\"","'");
        String titleString = analysisObject.title() == null ? "" : analysisObject.title().replace("\"","'");

        String description = analysisObject.description() == null ? "" : analysisObject.description().replace("\"","'");

        String comment = analysisObject.comment() == null ? "" : analysisObject.comment().replace("\"","'");
        String details = analysisObject.analysisDetails() == null ? "" : analysisObject.analysisDetails().replace("\"","'");
        String severity = Severity.getAzureSeverityFromDTSeverity(analysisObject.severity());

        String priority  = analysisObject.priority() == null ? "-1" : analysisObject.priority();
        String size = analysisObject.size() == null ? "1" : analysisObject.size();
        String tags = analysisObject.tags() == null ? "" : analysisObject.tags().replace(",",";").replace("\"","'");

        String title = prefix + ": " + titleString;
        String reproStepsTable = buildReproStepsTable(analysisObject.projectUUID(),analysisObject.component(),analysisObject.componentVersion(),analysisObject.vulnerability(),analysisObject.baseScore(),details);
        String analysis = getNowTime() + "<br>" + comment;

        String vectorString = "<br>" + analysisObject.cvssV3Vector();

        List<FieldValuePair> fieldValuePairList = new ArrayList<>();

        // Default fields
        fieldValuePairList.add(new FieldValuePair("System.Title", title));
        fieldValuePairList.add(new FieldValuePair("System.Description", description));
        fieldValuePairList.add(new FieldValuePair("System.Tags", tags));

        // Common Microsoft fields
        fieldValuePairList.add(new FieldValuePair("Microsoft.VSTS.Common.Severity", severity));
        fieldValuePairList.add(new FieldValuePair("Microsoft.VSTS.Common.Priority", priority));
        fieldValuePairList.add(new FieldValuePair("Microsoft.VSTS.Scheduling.Size", size));

        // Custom fields
        fieldValuePairList.add(new FieldValuePair("Custom.REPRO_STEPS", reproStepsTable + vectorString));
        fieldValuePairList.add(new FieldValuePair("Custom.BUG_ANALYSIS", analysis));

        return fieldValuePairList;
    }

    private static String buildReproStepsTable(String project, String component, String version, String CVE, String BaseScore, String investigation){

        List<String> headerFields = getHeaderFields();
        List<String> dataFields = getDataFields(project,component,version,CVE,BaseScore,investigation);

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

    private static List<String> getDataFields(String project, String component, String version, String CVE, String BaseScore, String investigation){
        List<String> dataFields = new ArrayList<>();

        dataFields.add(getNowTime());
        dataFields.add("Dependency Track");
        dataFields.add(project);
        dataFields.add(component);
        dataFields.add(version);
        dataFields.add("<a style='text-decoration: none;' href='https://nvd.nist.gov/vuln/detail/" + CVE + "'>" + CVE + "</a>");
        dataFields.add(BaseScore);
        dataFields.add(investigation);

        return dataFields;
    }

    private static List<String> getHeaderFields(){
        List<String> headerFields = new ArrayList<>();

        headerFields.add("Notification date");
        headerFields.add("Source");
        headerFields.add("Device/Project");
        headerFields.add("Component");
        headerFields.add("Current Version");
        headerFields.add("CVE (NVD link)");
        headerFields.add("Base Score (NVD)");
        headerFields.add("Investigation");

        return headerFields;
    }

    private static String getNowTime(){

        ZonedDateTime now = ZonedDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm z");

        return now.format(formatter);
    }
}
