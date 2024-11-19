package org.dependencytrack.resources.custom.core;


import io.swagger.v3.oas.models.PathItem;
import org.dependencytrack.resources.custom.common.FieldValuePair;
import org.dependencytrack.resources.custom.exceptions.AzureWorkItemException;
import org.dependencytrack.resources.custom.exceptions.ConnectionException;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

public class AzureDevOpsWorkItemsService {

    private static String buildProjectUrl(String organization) {
        return String.format("https://dev.azure.com/%s/_apis/projects?api-version=7.0", organization);
    }

    private static String buildCreateWorkItemUrl(String organization, String project, String workItem) {
        return String.format("https://dev.azure.com/%s/%s/_apis/wit/workitems/$%s?api-version=7.1-preview.3", organization, project, workItem);
    }

    private static String buildUpdateWorkItemUrl(String organization, String project, String workItemID) {
        return String.format("https://dev.azure.com/%s/%s/_apis/wit/workitems/%s?api-version=7.1-preview.3", organization, project, workItemID);
    }

    private static String buildSelectWorkItemUrl(String organization, String project) {
        return String.format("https://dev.azure.com/%s/%s/_apis/wit/wiql?api-version=7.0", organization, project);
    }

    private static String buildWIQLQuery(String project, String title){
        return "{ \"query\": \"SELECT * FROM WorkItems WHERE [System.TeamProject] = '" + project + "' AND [System.Title] = '" + title.replace("'","''") + "'\" }";
    }

    private static  HttpRequest createHttpRequest(String url, String pat, String contentType, PathItem.HttpMethod method, String body) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Basic " + encodeBase64(":" + pat))
                .header("Content-Type", contentType)
                .method(method.name(), HttpRequest.BodyPublishers.ofString(body))
                .build();
    }

    public static boolean projectExists(String organization, String project, String pat) throws ConnectionException {

        String url = buildProjectUrl(organization);
        HttpURLConnection connection = initializeConnection(pat, url, "GET");

        try {

            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK){
                String jsonResponse = getResponse(connection);
                return parseProjectExists(jsonResponse, project);
            }

        } catch (IOException e){
            throw new ConnectionException("Unable to connect to Azure DevOps API", e);
        }

        return false;
    }

    public static void createAzureDevOpsIssue(String organization, String project, String pat, String workItem, List<FieldValuePair> fieldValuePairList) throws ConnectionException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            String url = buildCreateWorkItemUrl(organization, project, workItem);

            String jsonPayload = PayloadBuilder.buildPayload(fieldValuePairList);

            HttpRequest request = createHttpRequest(url, pat, "application/json-patch+json", PathItem.HttpMethod.POST,jsonPayload);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == HttpURLConnection.HTTP_CREATED || response.statusCode() == HttpURLConnection.HTTP_OK)
                System.out.println("Bug created successfully.");
            else
                throw new ConnectionException("Failed to create bug. Response code: " + response.statusCode());

        } catch (IOException | InterruptedException e) {
            throw new ConnectionException("Unable to establish connection to Azure DevOps API", e);
        }

    }

    public static void updateAzureDevOpsIssue(String organization, String project, String pat, String workItemID, List<FieldValuePair> fieldValuePairList) throws ConnectionException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            String url = buildUpdateWorkItemUrl(organization, project, workItemID);

            String jsonPayload = PayloadBuilder.buildPayload(fieldValuePairList);

            HttpRequest request = createHttpRequest(url, pat, "application/json-patch+json", PathItem.HttpMethod.PATCH,jsonPayload);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == HttpURLConnection.HTTP_OK)
                System.out.println("Bug updated successfully.");
            else
                throw new ConnectionException("Failed to update bug. Response code: " + response.statusCode());

        } catch (IOException | InterruptedException e) {
            throw new ConnectionException("Unable to establish connection to Azure DevOps API", e);
        }

    }

    private static HttpURLConnection initializeConnection(String pat, String url, String method) throws ConnectionException {

        try {

            URL obj = URI.create(url).toURL();

            HttpURLConnection connection = (HttpURLConnection) obj.openConnection();

            connection.setRequestMethod(method);
            connection.setRequestProperty("Authorization", "Basic " + getEncodedAuth(pat));

            return connection;

        } catch (IOException e) {
            throw new ConnectionException("Unable to initialize connection to Azure DevOps API", e);
        }
    }

    private static void setRequestPropertiesForJson(HttpURLConnection connection) {
        connection.setRequestProperty("Content-Type", "application/json-patch+json");
        connection.setDoOutput(true);
    }

    private static String getEncodedAuth(String pat) {
        pat = pat + ":";
        return Base64.getEncoder().encodeToString(pat.getBytes(StandardCharsets.UTF_8));
    }

    private static void sendPayload(HttpURLConnection connection, String jsonPayload) throws ConnectionException {

        try (OutputStream os = connection.getOutputStream()) {

            byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);

        } catch (IOException e) {
            throw new ConnectionException("Unable to send payload to Azure DevOps API", e);
        }
    }

    private static String getResponse(HttpURLConnection connection) throws ConnectionException {

        StringBuilder response = new StringBuilder();
        String inputLine;

        try (InputStream inputStream = connection.getInputStream()) {

            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

            while ((inputLine = bufferedReader.readLine()) != null) response.append(inputLine);

            return response.toString();

        } catch (IOException e) {
            throw new ConnectionException("Unable to get response from Azure DevOps API", e);
        }
    }

    private static boolean parseProjectExists(String jsonResponse, String projectNameToFind) {

        JSONObject json = new JSONObject(jsonResponse);
        JSONArray projects = json.getJSONArray("value");

        for (int projectIdx = 0; projectIdx < projects.length(); projectIdx++) {

            String projectName = projects.getJSONObject(projectIdx).getString("name");
            if (projectName.equalsIgnoreCase(projectNameToFind)) return true;

        }

        return false;
    }


    private static String encodeBase64(String value) {
        return java.util.Base64.getEncoder().encodeToString(value.getBytes());
    }


    public static Integer checkIfWorkItemExistsInAzure (String organization, String project, String pat, String title) throws ConnectionException, AzureWorkItemException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            String  url = buildSelectWorkItemUrl(organization, project);

            String wiqlQuery = buildWIQLQuery(project, title);

            HttpRequest request = createHttpRequest(url, pat, "application/json", PathItem.HttpMethod.POST,wiqlQuery);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == HttpURLConnection.HTTP_OK) {
                JSONObject jsonObject = new JSONObject(response.body());
                JSONArray workItems = jsonObject.getJSONArray("workItems");

                if (!workItems.isEmpty()) {
                    if(workItems.length()!=1) {
                        throw new AzureWorkItemException("Work items length must be equals 1, but it is " + workItems.length());
                    }else {
                        String stringOfWorkItem = workItems.get(0).toString();
                        String stringOfIndex = stringOfWorkItem.substring(stringOfWorkItem.indexOf(":")+1,stringOfWorkItem.indexOf(","));
                        return Integer.parseInt(stringOfIndex);
                    }
                }
            }else
                throw new ConnectionException("Failed to check if bug exists. Response code: " + response.statusCode());

        } catch (IOException | InterruptedException e) {
            throw new ConnectionException("Unable to establish connection to Azure DevOps API", e);
        }
        return -1;
    }

}
