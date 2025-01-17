package org.dependencytrack.resources.custom.core;


import io.swagger.v3.oas.models.PathItem;
import org.dependencytrack.resources.custom.common.FieldValuePair;
import org.dependencytrack.resources.custom.dataObjects.WorkItemObject;
import org.dependencytrack.resources.custom.exceptions.AzureWorkItemException;
import org.dependencytrack.resources.custom.exceptions.ConnectionException;
import org.dependencytrack.resources.custom.exceptions.DatabaseException;
import org.dependencytrack.resources.custom.resources.DatabaseResource;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AzureDevOpsWorkItemsService {
    private static final Pattern organizationPattern = Pattern.compile("https?://(www)?\\.[a-zA-Z0-9]+(\\.[a-zA-Z0-9]+/[a-zA-Z0-9]+)*/?");



    private static String buildCreateWorkItemUrl(String organization, String project, String workItem) {
        Matcher matcher = organizationPattern.matcher(organization);
        if(matcher.find()) {
            return String.format("%s/%s/_apis/wit/workitems/$%s?api-version=7.1-preview.3", organization.charAt(organization.length()-1)=='/'? organization : organization+"/", project, workItem);
        }
        return String.format("https://dev.azure.com/%s/%s/_apis/wit/workitems/$%s?api-version=7.1-preview.3", organization, project, workItem);
    }

    private static String buildUpdateWorkItemUrl(String organization, String project, String workItemID) {
        Matcher matcher = organizationPattern.matcher(organization);
        if(matcher.find()) {
            return String.format("%s/%s/_apis/wit/workitems/%s?api-version=7.1-preview.3", organization.charAt(organization.length()-1)=='/'? organization : organization+"/", project, workItemID);
        }
        return String.format("https://dev.azure.com/%s/%s/_apis/wit/workitems/%s?api-version=7.1-preview.3", organization, project, workItemID);
    }

    private static String buildSelectWorkItemUrl(String organization, String project) {
        Matcher matcher = organizationPattern.matcher(organization);
        if(matcher.find()) {
            return String.format("%s/%s/_apis/wit/wiql?api-version=7.0", organization.charAt(organization.length()-1)=='/'? organization : organization+"/", project);
        }
        return String.format("https://dev.azure.com/%s/%s/_apis/wit/wiql?api-version=7.0", organization, project);
    }

    private static String buildWIQLQuery(String project, int workItemID){
        return "{ \"query\": \"SELECT * FROM WorkItems WHERE [System.TeamProject] = '" + project + "' AND [ID] = '" + workItemID + "'\" }";
    }


    public static void createAzureDevOpsIssue(WorkItemObject workItemObject,String organization, String project, String pat, String workItemType, List<FieldValuePair> fieldValuePairList) throws ConnectionException, AzureWorkItemException {

        verifyFilledFields(organization, project, pat);

        try (HttpClient client = HttpClient.newHttpClient()) {
            String url = buildCreateWorkItemUrl(organization, project, workItemType);

            String jsonPayload = PayloadBuilder.buildPayload(fieldValuePairList);

            HttpRequest request = createHttpRequest(url, pat, "application/json-patch+json", PathItem.HttpMethod.POST,jsonPayload);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (!(response.statusCode() == HttpURLConnection.HTTP_CREATED) && responseCodeNotOK(response.statusCode()))
                throw new ConnectionException("Failed to create bug. Response code: " + response.statusCode() + " " + response.body());

            int id =  new JSONObject(response.body()).getInt("id");

            String workItemURL = new JSONObject(response.body()).getJSONObject("_links").getJSONObject("html").getString("href");
            DatabaseResource.saveWorkItem(workItemObject,id, workItemURL);

        } catch (IOException | InterruptedException e) {
            throw new ConnectionException("Unable to establish connection to Azure DevOps API", e);
        } catch (AzureWorkItemException e) {
            throw new AzureWorkItemException(e.getMessage());
        } catch (DatabaseException ignore) {}
    }


    public static void updateAzureDevOpsIssue(WorkItemObject workItemObject,String organization, String project, String pat, Integer workItemID, List<FieldValuePair> fieldValuePairList) throws ConnectionException, AzureWorkItemException {

        verifyFilledFields(organization, project, pat);

        try (HttpClient client = HttpClient.newHttpClient()) {

            String url = buildUpdateWorkItemUrl(organization, project, String.valueOf(workItemID));

            updateFieldValuePairs(fieldValuePairList, url, pat, client);
            String jsonPayload = PayloadBuilder.buildPayload(fieldValuePairList);

            HttpRequest request = createHttpRequest(url, pat, "application/json-patch+json", PathItem.HttpMethod.PATCH,jsonPayload);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (responseCodeNotOK(response.statusCode()))
                throw new ConnectionException("Failed to update bug. Response code: " + response.statusCode() + response.body());

            String workItemURL = new JSONObject(response.body()).getJSONObject("_links").getJSONObject("html").getString("href");
            DatabaseResource.saveWorkItem(workItemObject, workItemID, workItemURL);

        } catch (IOException | InterruptedException e) {
            throw new ConnectionException("Unable to establish connection to Azure DevOps API", e);
        } catch (AzureWorkItemException | DatabaseException e) {
            throw new AzureWorkItemException("",e);
        }
    }

    private static void updateFieldValuePairs(List<FieldValuePair> fieldValuePairList, String url, String pat, HttpClient client) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Basic " + encodeBase64(":" + pat))
                .GET()
                .build();

        HttpResponse<String> jsonResponse = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONObject jsonObject = new  JSONObject(jsonResponse.body());

        JSONObject fields = (JSONObject) jsonObject.get("fields");
        String reproTable = fields.has("Custom.REPRO_STEPS") ? fields.getString("Custom.REPRO_STEPS"):"";
        String analysis = fields.has("Custom.BUG_ANALYSIS") ? fields.getString("Custom.BUG_ANALYSIS"):"";

        String newValue;
        for (FieldValuePair fieldValuePair : fieldValuePairList) {

            if( !fieldValuePair.fieldName().equals("Custom.REPRO_STEPS") && !fieldValuePair.fieldName().equals("Custom.BUG_ANALYSIS"))
              continue;

            newValue = fieldValuePair.fieldValue();

            if (fieldValuePair.fieldName().equals("Custom.REPRO_STEPS")) fieldValuePair.setFieldValue(newValue.replace("\"","'") + "<br><br>" + reproTable.replace("\"","'"));
            else fieldValuePair.setFieldValue(newValue.replace("\"","'") + "<br><br>" + analysis);
        }
    }

    public static int getWorkItemID(String organization, String project, String pat, WorkItemObject workItemObject) throws ConnectionException, AzureWorkItemException {

        try (HttpClient client = HttpClient.newHttpClient()) {

            String  url = buildSelectWorkItemUrl(organization, project);

            int workItemID = DatabaseResource.getWorkItemID(workItemObject);

            if (workItemID == -1) return -1;
            else if (workItemID == -2) throw new AzureWorkItemException("Error accessing the local work item database");

            String wiqlQuery = buildWIQLQuery(project, workItemID);

            HttpRequest request = createHttpRequest(url, pat, "application/json", PathItem.HttpMethod.POST, wiqlQuery);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (responseCodeNotOK(response.statusCode()))
                throw new ConnectionException("Failed to check if work item exists. Response code: " + response.statusCode());

            JSONObject jsonObject = new JSONObject(response.body());
            JSONArray workItems = jsonObject.getJSONArray("workItems");

            if (workItems.isEmpty()) return -1;
            if(workItems.length() > 1 )  throw new AzureWorkItemException("Found " + workItems.length() + " work items with the same ID.");

            String workItemString = workItems.get(0).toString();
            String IDString = workItemString.substring(workItemString.indexOf(":") + 1, workItemString.indexOf(","));
            return Integer.parseInt(IDString);

        } catch (IOException | InterruptedException e) {
            throw new ConnectionException("Unable to establish connection to Azure DevOps API", e);
        }
    }

    private static  HttpRequest createHttpRequest(String url, String pat, String contentType, PathItem.HttpMethod method, String body) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Basic " + encodeBase64(":" + pat))
                .header("Content-Type", contentType)
                .method(method.name(), HttpRequest.BodyPublishers.ofString(body))
                .build();
    }

    private static String encodeBase64(String value) {
        return java.util.Base64.getEncoder().encodeToString(value.getBytes());
    }

    private static boolean responseCodeNotOK(int responseCode) {
        return responseCode != HttpURLConnection.HTTP_OK;
    }

    private static void verifyFilledFields(String organization, String project, String pat){
        if(organization == null) throw new IllegalArgumentException("Organization missing for this project");
        else if(project == null ) throw new IllegalArgumentException("Azure DevOps project name missing");
        else if(pat == null) throw new IllegalArgumentException("Azure DevOps access token missing for organization");
    }
}
