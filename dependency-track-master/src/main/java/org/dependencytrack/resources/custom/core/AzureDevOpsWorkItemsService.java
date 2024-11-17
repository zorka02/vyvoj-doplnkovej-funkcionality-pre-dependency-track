package org.dependencytrack.resources.custom.core;


import org.dependencytrack.resources.custom.common.FieldValueMapper;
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

    public static void createAzureDevOpsIssue(String organization, String project, String pat, String workItem, List<FieldValueMapper> fieldValueMapperList) throws ConnectionException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            String url = buildCreateWorkItemUrl(organization, project, workItem);

            String jsonPayload = PayloadBuilder.buildPayload(fieldValueMapperList);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Basic " + encodeBase64(":" + pat))
                    .header("Content-Type", "application/json-patch+json")
                    .method("POST", HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == HttpURLConnection.HTTP_CREATED || response.statusCode() == HttpURLConnection.HTTP_OK)
                System.out.println("Bug created successfully.");
            else
                throw new ConnectionException("Failed to create bug. Response code: " + response.statusCode());

        } catch (IOException | InterruptedException e) {
            throw new ConnectionException("Unable to establish connection to Azure DevOps API", e);
        }

    }

    public static void updateAzureDevOpsIssue(String organization, String project, String pat, String workItemID, List<FieldValueMapper> fieldValueMapperList) throws ConnectionException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            String url = buildUpdateWorkItemUrl(organization, project, workItemID);

            String jsonPatch = PayloadBuilder.buildPayload(fieldValueMapperList);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Basic " + encodeBase64(":" + pat))
                    .header("Content-Type", "application/json-patch+json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonPatch))
                    .build();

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

}
