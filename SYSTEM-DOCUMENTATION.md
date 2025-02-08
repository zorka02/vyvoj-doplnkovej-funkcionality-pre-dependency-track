# System documentation

This project extends Dependency-Track, a third-party component analysis tool, by introducing new features which allow users to create custom assessments for specific vulnerabilities. 

Following chapters show the implementation of the new features. The system documentation is divided into following sections: 

- [General Setup](#general-setup)
- [Dependency-Track Api-Server](#dependency-track-api-server)
- [Dependency-Track Front-end](#dependency-track-front-end)

## General setup

### Prerequisites

#### Hardware requirements

- Container Requirements (**API Server**)

| Resource  | Minimum | Recommended |
|-----------|---------|-------------|
| RAM       | 4.5GB   | 16GB        |
| CPU Cores | 2       | 4           |

- Container Requirements (**Front End**)

| Resource  | Minimum | Recommended |
|-----------|---------|-------------|
| RAM       | 512MB   | 1GB         |
| CPU Cores | 1       | 2           |

---

### Tools requirements
The following tools are required to set up and run this project.

- **Java**
    - **Required version**: ≥21.0.2
    - **Installation**: [Download Java](https://www.oracle.com/java/technologies/downloads/)
    - **Check version**: `java -version`

- **Maven**
    - **Required version**: ≥3.9.6
    - **Installation**: [Download Maven](https://maven.apache.org/download.cgi)
    - **Check version**: `mvn -version`

- **Node.js and npm**
    - **Required version**:
        - **Node.js**: ≥v22.3.0
        - **npm**: ≥10.8.1
    - **Installation**: [Download Node.js](https://nodejs.org/en/download/package-manager)
    - **Check version**:
        - **Node.js**: `node -v`
        - **npm**: `npm -v`

- **Docker**
    - **Required version**: ≥27.3.1, build ce12230
    - **Installation**: [Download Docker](https://www.docker.com/products/docker-desktop/)
    - **Check version**: `docker -v`

### Installation

1. **Download the Repository from GitLab**
- Download GitLab Repository
    - Using GitLab UI: [GitLab Repository](https://git.kpi.fei.tuke.sk/juraj.molcan/vyvoj-doplnkovej-funkcionality-pre-dependency-track)
    - Using Command Line:
  ```bash 
  git clone git@git.kpi.fei.tuke.sk:juraj.molcan/vyvoj-doplnkovej-funkcionality-pre-dependency-track.git
  ```

2. **Installation Options**
- **Fresh installation**
    - Installation the application on desktop, automatically downloads necessary packages, create API Server and Frontend images and download the Postgres image.
    - Run the following command:
  ```bash
  .\fresh_install.bat
  ```

- **Full Deploy**
    - Reinstall the full application.
    - Run the following command:
  ```bash
  .\full_deploy.bat
  ```

- **API Server Deploy**
    - Reinstall only the API Server part of the application.
    - Run the following command:
  ```bash
  .\apiserver_deploy.bat
  ```

- **Front End Deploy**
    - Reinstall only the Front End part of the application.
    - Run the following command:
  ```bash
  .\frontend_deploy.bat
  ```

---

### Other Useful Links
- [Official Dependency-Track Documentation](https://docs.dependencytrack.org/)
- [GitHub Repository](https://github.com/DependencyTrack/dependency-track)

---

## Dependency-Track Api-Server

## [Common](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/common)

#### [FieldValuePair.java](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/common/FieldValuePair.java)

##### Description:
The `FieldValuePair` class represents a key-value pair where:

- **Field Name**: The name of the field.
- **Field Value**: The value associated with the field.

##### Fields:
- **`fieldName`** (`String`):  
  The name of the field. This field is final and cannot be changed once initialized.

- **`fieldValue`** (`String`):  
  The value associated with the field. This field can be updated using a setter method.

##### Constructors:
1. **`FieldValuePair(String fieldName, String fieldValue)`**  
   Creates an instance of the `FieldValuePair` class with the specified field name and value.

    - **Parameters:**
        - `fieldName` - The name of the field.
        - `fieldValue` - The value associated with the field.

##### Methods:
1. **`String fieldName()`**  
   Returns the name of the field.

    - **Returns:**  
      The `fieldName` as a `String`.


2. **`String fieldValue()`**  
   Returns the value of the field.

    - **Returns:**  
      The `fieldValue` as a `String`.


3. **`void setFieldValue(String fieldValue)`**  
   Updates the value of the field.

    - **Parameters:**
        - `fieldValue` - The new value to set.


#### [Severity.java](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/common/Severity.java) enum

##### Description:
The `Severity` enum represents different severity levels of a vulnerability and maps between two representations:
- **Dependency-Track severity** (`DTseverityString`)
- **Azure DevOps severity** (`AzureSeverityString`)

##### Enum Constants:
Each constant has two associated severity strings:

1. **CRITICAL**
    - DTseverityString: `"Critical"`
    - AzureSeverityString: `"1 - Critical"`

2. **HIGH**
    - DTseverityString: `"High"`
    - AzureSeverityString: `"2 - High"`

3. **MEDIUM**
    - DTseverityString: `"Medium"`
    - AzureSeverityString: `"3 - Medium"`

4. **LOW**
    - DTseverityString: `"Low"`
    - AzureSeverityString: `"4 - Low"`

5. **UNASSIGNED**
    - DTseverityString: `"Unassigned"`
    - AzureSeverityString: `"5 - Unassigned"`


##### Fields:
1. **`AzureSeverityString`** (`String`)  
   The Azure DevOps severity string associated with the enum constant.

2. **`DTseverityString`** (`String`)  
   The Dependency-Track severity string associated with the enum constant.


##### Constructor:
**`Severity(String DTseverityString, String AzureSeverityString)`**  
Initializes the severity level with the given Dependency-Track and Azure DevOps severity strings.

- **Parameters:**
    - `DTseverityString`: The Dependency-Track severity representation.
    - `AzureSeverityString`: The Azure DevOps severity representation.

##### Methods:

1. **`static String getAzureSeverityFromDTSeverity(String DTSeverityValue)`**  
   Maps a Dependency-Track severity value to the corresponding Azure DevOps severity string.

    - **Parameters:**
        - `DTSeverityValue` - The Dependency-Track severity value to be mapped.

    - **Returns:**
        - The corresponding `AzureSeverityString` if the value is found.
        - Defaults to `"5 - Unassigned"` if the value is empty or not found.


2. **`String toString()`**  
   Overrides the `toString()` method to return the `AzureSeverityString`.

    - **Returns:**
        - The `AzureSeverityString` for the enum constant.


## [Core](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/core)

### [AzureDevOpsWorkItemsService](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/core/AzureDevOpsWorkItemsService.java)

### `createAzureDevOpsIssue` API
```java
public static void createAzureDevOpsIssue(WorkItemObject workItemObject, String baseURL, String organization, String project, String pat, String workItemType, List<FieldValuePair> fieldValuePairList) throws ConnectionException, AzureWorkItemException;
```

#### Arguments:
1. **`workItemObject`** (`WorkItemObject`) – Contains work item data to be used for creating the work item.
2. **`baseURL`** (`String`) – Contains work item data to be used for creating the work item.
3. **`organization`** (`String`) – Contains work item data to be used for creating the work item.
4. **`project`** (`String`) – Contains work item data to be used for creating the work item.
5. **`pat`** (`String`) – Contains work item data to be used for creating the work item.
6. **`workItemType`** (`String`) – Contains work item data to be used for creating the work item.
7. **`fieldValuePairList`** (`List<FieldValuePair>`) – Contains work item data to be used for creating the work item.


#### Description:

This endpoint create HTTP request to create work item in Azure DevOps.


#### Response:

- **HTTP Status 200 (OK)**:
    - The work item was successfully created.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as Azure DevOps connection issue.

### `updateAzureDevOpsIssue`
```java
public static void updateAzureDevOpsIssue(WorkItemObject workItemObject,String baseURL,String organization, String project, String pat, Integer workItemID, List<FieldValuePair> fieldValuePairList) throws ConnectionException, AzureWorkItemException;
```

#### Arguments:

Following arguments contain work item data to be used for creating the work item.

1. **`workItemObject`** (`WorkItemObject`)
2. **`baseURL`** (`String`)
3. **`organization`** (`String`)
4. **`project`** (`String`)
5. **`pat`** (`String`)
6. **`workItemType`** (`String`)
7. **`fieldValuePairList`** (`List<FieldValuePair>`)


#### Description:

This endpoint creates HTTP request to update work item in Azure DevOps.


#### Response:

- **HTTP Status 200 (OK)**:
    - The work item was successfully updated.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as Azure DevOps connection issue.

### `updateAzureDevOpsIssue`
```java
private static void updateFieldValuePairs(List<FieldValuePair> fieldValuePairList, String url, String pat, HttpClient client) throws IOException, InterruptedException;
```

#### Arguments:
1. **`fieldValuePairList`** (`List<FieldValuePair>`) – Contains list of combinations of field name and their value.
2. **`url`** (`String`) – Contains work item data to be used for creating the work item.
3. **`pat`** (`String`) – Contains work item data to be used for creating the work item.
4. **`client`** (`HttpClient`) – Contains HTTP Client Object.


#### Description:
This endpoint creates HTTP request to get data from existing work item in Azure DevOps and update FieldValue object.


## [Data objects](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects)

### [ProjectData](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects/ProjectData.java) Record

#### Description:
The `ProjectData` record represents data associated with a project.

#### Fields:
1. **`UUID`** (`String`):  
   The universally unique identifier (UUID) for the project in Dependency-Track.
    - **Validation:** Must match the format of a 36-character UUID (`xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`).


2. **`baseURL`** (`String`):  
   Base URL of AzureDevOps instance.
    - **Validation:** None.


3. **`workItemName`** (`String`):  
   Name of work item in AzureDevOps.
    - **Validation:** None.


4. **`azureAlias`** (`String`):  
   The alias for the project in Azure DevOps.
    - **Validation:** Must be a valid combination of English and Slovak characters (up to 50 characters).


5. **`organization`** (`String`):  
   The Azure DevOps organization associated with the project.
    - **Validation:** Must be a valid combination of English characters (up to 50 characters).


6. **`prefix`** (`String`):  
   An optional prefix associated with the project.
    - **Validation:** Must be a valid combination of English characters and : symbol.


7. **`tags`** (`String`):  
   Optional tags associated with the project.
    - **Validation:** Must be a valid combination of English characters separated by comma.


8. **`useApi`** (`boolean`):  
   A flag indicating whether the project uses an API or URL method of work item creation.

#### Constructor:
The `ProjectData` record includes a custom constructor to initialize all fields.

###### **`ProjectData(String UUID, String azureAlias, String organization, String prefix, String tags, boolean useApi)`**

### [AccessTokenObject](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects/AccessTokenObject.java) Record

#### Description:
The `AccessTokenObject` record represents an access token for Azure DevOps with associated user details from Dependency-Track.

#### Fields:
1. **`pat`** (`String`):  
   The personal access token for Azure DevOps (PAT).
    - **Validation:** Must be a valid 84-character string.


2. **`username`** (`String`):  
   The Dependency-Track username associated with the access token.
    - **Validation:** Must be a valid combination of Latin and Slovak characters (up to 50 characters).


3. **`organization`** (`String`):  
   The Azure DevOps organization associated with the access token.
    - **Validation:** Must be a valid combination of Latin characters (up to 50 characters).

#### Constructor:
The `AccessTokenObject` record includes a custom constructor to initialize all fields.

###### **`AccessTokenObject(String pat, String username, String organization)`**

### [WorkItemObject](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects/WorkItemObject.java) Record

#### Description:
The `WorkItemObject` record represents Azure DevOps work item in the system, associated with a project, component, and vulnerability.

#### Fields:
1. **`projectUUID`** (`String`):  
   The universally unique identifier (UUID) for the project.
    - **Validation:** Must match the format of a 36-character UUID (`xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`).


2. **`component`** (`String`):  
   The universally unique identifier (UUID) for the component.
    - **Validation:** Must match the format of a 36-character UUID (`xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`).


3. **`vulnerability`** (`String`):  
   The CVE (Common Vulnerabilities and Exposures) identifier for the vulnerability.
    - **Validation:** Must match the pattern for a valid CVE identifier (`CVE-###### -###### ##`).


4. **`cvss_vector`** (`String`):  
   The CVSS (Common Vulnerability Scoring System) vector associated with the vulnerability.
    - **Validation:** None.


5. **`azure_url`** (`String`):  
   The Azure URL related to the work item.
    - **Validation:** None.


#### Constructor:
The `WorkItemObject` record includes a custom constructor to initialize all fields.

###### **`WorkItemObject(String projectUUID, String component, String vulnerability, String cvss_vector, String azure_url)`**


### [AnalysisObject](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects/AnalysisObject.java) Record

#### Description:
The `AnalysisObject` record represents an analysis result for a vulnerability in a component, providing detailed information about the project, component, vulnerability, severity, and other relevant attributes.

#### Fields:
1. **`title`** (`String`):  
   The title of the analysis.
    - **Validation:** None.


2. **`projectUUID`** (`String`):  
   The universally unique identifier (UUID) for the project.
    - **Validation:** Must match the format of a 36-character UUID (`xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`).


3. **`component`** (`String`):  
   The universally unique identifier (UUID) for the component.
    - **Validation:** Must match the format of a 36-character UUID (`xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`).


4. **`vulnerability`** (`String`):  
   The universally unique identifier (UUID) for the vulnerability.
    - **Validation:** Must match the format of a 36-character UUID (`xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`).


5. **`analysisDetails`** (`String`):  
   The details of the analysis.
    - **Validation:** Must contain only printable characters.


6. **`comment`** (`String`):  
   A comment related to the analysis.
    - **Validation:** Must contain only printable characters.


7. **`description`** (`String`):  
   A description of the analysis.
    - **Validation:** None.


8. **`severity`** (`String`):  
   The severity level of the vulnerability.
    - **Validation:** None.


9. **`username`** (`String`):  
   The Dependency-Track username associated with the analysis.
    - **Validation:** None.


10. **`priority`** (`String`):  
    The priority of the work item in Azure DevOps.
    - **Validation:** None.


11. **`size`** (`String`):  
    The size of the work item in Azure DevOps.
    - **Validation:** None.


12. **`prefix`** (`String`):  
    An optional prefix for the analysis title.
    - **Validation:** Must contain only English characters and the `:` symbol.


13. **`tags`** (`String`):  
    Tags associated with the analysis.
    - **Validation:** Must contain only English characters and commas.


14. **`baseScore`** (`String`):  
    The base score of the vulnerability.
    - **Validation:** None.


15. **`componentVersion`** (`String`):  
    The version of the component being analyzed.
    - **Validation:** None.


16. **`cvssV3Vector`** (`String`):  
    The CVSS v3 vector for the vulnerability.
    - **Validation:** None.

17. **`workItemName`** (`String`):  
    Name of work item in AzureDevOps.
    - **Validation:** None.

#### Constructor:
The `AnalysisObject` record includes a custom constructor to initialize all fields.

###### **`AnalysisObject(String title, String projectUUID, String component, String vulnerability, String analysisDetails, String comment, String description, String severity, String username, String priority, String size, String prefix, String tags, String baseScore, String componentVersion, String cvssV3Vector, String workItemName)`**

## [Exceptions](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/exceptions)

#### [`AzureWorkItemException.java`](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/exceptions/AzureWorkItemException.java)
###### Description:
Custom exception that extends the standard Java `Exception` class. It is designed to handle errors specific to operations involving Azure work items.

###### Features:
- Provides constructors to create an exception with a custom error message.
- Allows inclusion of a cause to provide additional context for the error.

#### [`ConnectionException.java`](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/exceptions/ConnectionException.java)
###### Description:
Custom exception that extends the standard Java `Exception` class. It is designed to handle errors related to the inability to connect to Postgres database.

###### Features:
- Provides constructors to create an exception with a custom error message.
- Allows inclusion of a cause to provide additional context for the error.

#### [`DatabaseException.java`](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/exceptions/DatabaseException.java)
###### Description:
Custom exception that extends the standard Java `Exception` class. It is designed to handle errors specific to database operations like saving and reading data from and tu Postgres database.

###### Features:
- Provides constructors to create an exception with a custom error message.
- Allows inclusion of a cause to provide additional context for the error.

## [Resources](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources)

### [AzureResource](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources/AzureResource.java)
Class for functions that create maintain and execute queries on Azure DevOps. All API endpoints in this class start with `custom/azure`

### `azureBugManager` API
```java
@POST
@Path("/createBug")
@Consumes(MediaType.APPLICATION_JSON)
public Response azureBugManager(AnalysisObject analysisObject);
```

#### Arguments:
1. **`analysisObject`** (`AnalysisObject`) – Contains work item data to be used for creating or updating the work item.


#### Description:

This endpoint checks if a work item was already created before and already exists in Azure DevOps.

- **If the combination exists:**
    - The function updates the existing work item on Azure DevOps.

- **If the combination does not exist:**
    - A new work item is created with the specified values.

#### Response:

- **HTTP Status 200 (OK)**:
    - The work item was successfully created or updated.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as Azure DevOps connection issue.


### `createAzureBug`
```java
private Response createAzureBug(WorkItemObject workItemObject,List<FieldValuePair> fvList, ProjectData projectData, String pat, String workItemName);
```

#### Arguments:
1. **`workItemObject`** (`WorkItemObject`) – Contains work item data to be used for creating the work item.
2. **`fvList`** (`List<FieldValuePair>`) – Contains list of combinations of field name and their value to be used for creating the work item.
3. **`projectData`** (`ProjectData`) – Contains work item data to be used when creating the work item.
4. **`pat`** (`String`) – Contains work item data to be used when creating the work item.
5. **`workItemName`** (`String`) – Azure DevOps work item type to be used when creating the work item.

#### Description:

This function creates a new work item in Azure DevOps.

#### Response:

- **HTTP Status 200 (OK)**:
    - The work item was successfully created.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as Azure DevOps connection issue.


### `updateAzureBug`
```java
private Response updateAzureBug(WorkItemObject workItemObject,List<FieldValuePair> fvList, ProjectData projectData, String pat, Integer workItemID);
```

#### Arguments:
1. **`workItemObject`** (`WorkItemObject`) – Contains work item data to be used for updating the work item.
2. **`fvList`** (`List<FieldValuePair>`) – Contains list of combinations of field name and their value to be used for updating the work item.
3. **`projectData`** (`ProjectData`) – Contains work item data to be used when updating the work item.
4. **`pat`** (`String`) – Contains work item data to be used when updating the work item.
5. **`workItemID`** (`Integer`) – Work item ID in Azure DevOps to be used when updating the work item.

#### Description:

This function updates existing work items in Azure DevOps suing their ID.

#### Response:

- **HTTP Status 200 (OK)**:
    - The work item was successfully updated.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as Azure DevOps connection issue.

### `getFieldValuePairs`
```java
private static List<FieldValuePair> getFieldValuePairs(AnalysisObject analysisObject);
```

#### Arguments:
1. **`analysisObject`** (`AnalysisObject`) – Contains work item data to be used for converting to FieldValue pair.

#### Description:

This function converts AnalysisObject to list of FieldValue pairs

#### Response:

- List of combinations Azure DevOps field names with their values

### `buildReproStepsTable`
```java
private static String buildReproStepsTable(String project, String component, String version, String CVE, String BaseScore, String investigation);
```

#### Arguments:
1. **`project`** (`String`) – Contains project name in DT.
2. **`component`** (`String`) – Contains comment form DT.
3. **`version`** (`String`) – Contains version of component.
4. **`CVE`** (`String`) – Contains CVE name.
5. **`BaseScore`** (`String`) – Contains base CVSS score from NVD.
6. **`investigation`** (`String`) – Contains analysis details from DT.

#### Description:

This function creates repro steps table

#### Response:

- HTML table as string

### [DatabaseResource](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources/DatabaseResource.java)
Class for functions that create, maintain and execute queries on P  ostgres database. All API endpoints in this class start with `custom/postgres`

### `saveWorkItemURL` API
```java
@POST
@Path("/saveWorkItemURL")
public Response saveWorkItemURL(WorkItemObject workItemObject);
```

#### Arguments:
1. **`workItemObject`** (`WorkItemObject`) – Contains work item data to be saved or updated.

#### Description:

This endpoint checks if a combination of project UUID, component, and vulnerability already exists in the table.

- **If the combination exists:**
    - The function updates the CVSS vector and Azure DevOps URL with the provided values.

- **If the combination does not exist:**
    - A new entry is inserted into the table with the specified values.

#### Response:

- **HTTP Status 200 (OK)**:
    - The work item was successfully saved or updated.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as a database connection issue or SQL exception.

### `saveWorkItem`
```java
public void saveWorkItem(WorkItemObject workItemObject, int workItemID, String azureURL);
```

#### Arguments:
1. **`workItemObject`** (`WorkItemObject`) – Contains work item data to be saved or updated.
2. **`workItemID`** (`workItemID`) – Work item ID in AzureDevOps.
3. **`azureURL`** (`String`) – Work item URL in AzureDevOps.

#### Description:

Checks if provided ID is present in the work item table.

- **If present:**
    - The function updates the CVSS vector and Azure DevOps URL with the provided values.

- **If not present:**
    - A new entry is inserted into the table with the specified values.

#### Response:

- **None (OK)**:
    - The work item was successfully saved or updated.

- **throws ConnectionException**:
    - An error occurred while creating or closing connection with the database.

- **throws AzureWorkItemException**:
    - An error occurred while inserting or updating data inside work item table.


### `saveAccessToken` API
```java
@POST
@Path("/savePAT")
public Response saveAccessToken(AccessTokenObject accessTokenObject);
```

#### Arguments:
1. **`accessTokenObject`** (`AcessTokenObject`) – Contains access token data to be saved or updated.

#### Description:

This endpoint checks if a combination of username and organization already exists in the table.

- **If the combination exists:**
    - The function updates the PAT value with the provided value.

- **If the combination does not exist:**
    - A new entry is inserted into the table with the specified values.

#### Response:

- **HTTP Status 200 (OK)**:
    - The access token was successfully saved or updated.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as a database connection issue or SQL exception.


### `saveProjectData` API
```java
@POST
@Path("/saveAzureProjectInfo")
public Response saveProjectData(ProjectData projectData);
```

#### Arguments:
1. **`projectData`** (`projectData`) – Contains project data to be saved or updated.

#### Description:

This endpoint checks if a specific UUID already exists in the table.

- **If the UUID exists:**
    - The function updates the alias, organization, base URL, work item name, tags, prefix and use api with the provided values.

- **If the UUID does not exist:**
    - A new entry is inserted into the table with the specified values.

#### Response:

- **HTTP Status 200 (OK)**:
    - The project data was successfully saved or updated.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as a database connection issue or SQL exception.


### `accessTokenAssigned` API
```java
@POST
@Path("/accessTokenAssigned")
public boolean accessTokenAssigned(AccessTokenObject accessTokenObject);
```

#### Arguments:
1. **`accessTokenObject`** (`AccessTokenObject`) – Contains username and organization name only.

#### Description:

This endpoint checks if a combination of username and organization name has a PAT assigned in the table.

- **If entry exists:**
    - Returns true.

- **If entry does not exist:**
    - Returns false.

#### Response:

- **true (OK)**:
    - The username and organization have PAT assigned.

- **false (OK | ERROR)**:
    - No PAT is assigned for the specific combination.
    - An error occurred while processing the request, such as a database connection issue or SQL exception.


### `getWorkItemID`
```java
public static int getWorkItemID(WorkItemObject workItemObject);
```

#### Arguments:
1. **`workItemObject`** (`WorkItemObject`) – Contains work item data.
#### Description:

Checks if a combination of project UUID, component and vulnerability has an assigned work item ID.

- **If combination exists:**
    - returns work item ID.

- **If combination does not exist:**
    - returns -1 to indicate that no result was found.

#### Response:

- **Work item ID (OK)**:
    - The work item was successfully saved or updated.

- **-1 (OK)**:
    - No work item was assigned for the specific combination provided.

- **-2 (ERROR)**:
    - An error occurred while executing select query or there was an error while creating tables.

- **throws ConnectionException**:
    - An error occurred while creating or closing connection with the database.

### `getAccessToken`
```java
public static String getAccessToken(String username, String organization);
```

#### Arguments:
1. **`username`** (`String`) – Username of logged user.
2. **`organization`** (`String`) – Azure DevOps organization name.

#### Description:

Checks if a combination of username and organization has a PAT assigned.

- **If PAT is assigned:**
    - returns work item ID.

- **If PAT is not assigned:**
    - throws DatabaseException.

#### Response:

- **PAT (OK)**:
    - The work item was successfully saved or updated.

- **NULL**:
    - Username contains potentially dangerous characters.

- **throws DataBaseException**:
    - No PAT is assigned.
    - An error occurred while executing query.

- **throws ConnectionException**:
    - An error occurred while creating or closing connection with the database.

### `getWorkItemCreationMethod` API
```java
@POST
@Path("/getWorkItemCreationMethod/{projectUUID}")
public static String getWorkItemCreationMethod(@PathParam("projectUUID") String projectUUID);
```

#### Arguments:
1. **`projectUUID`** (`String`) – Path parameter with project UUID.

#### Description:

Returns method of work item creation.

#### Response:

- **"API" (OK)**:
    - If selected project creates work items with API.

- **"URL" (OK)**:
    - If selected project creates work items with URL.

- **"" (ERROR)**:
    - Error while creating or closing connection.
    - Error while executing query.


### `getProjectInfo` API
```java
@POST
@Path("/getProjectInfo/{projectUUID}")
public static ProjectData getProjectInfo(@PathParam("projectUUID") String projectUUID);
```

#### Arguments:
1. **`projectUUID`** (`String`) – Path parameter with project UUID.

#### Description:

Returns project info for specific project UUID.

#### Response:

- **filled ProjectDataObject (OK)**:
    - Query executed successfully.

- **empty ProjectDataObject (ERROR)**:
    - Error while creating or closing connection.
    - Error while executing query.


### `getAzureItemURL` API
```java
@POST
@Path("/getAzureURL")
public static String getAzureItemURL(WorkItemObject workItemObject);
```

#### Arguments:
1. **`workItemObject`** (`WorkItemObject`) – Contains work item data.

#### Description:

Returns a work item AzureDevOps URL for a specific combination of project UUID, component a vulnerability.

#### Response:

- **AzureDevOps URL (OK)**:
    - Query executed successfully.

- **""  (OK | ERROR)**:
    - No entry matches specified combination.
    - Error while creating or closing connection.
    - Error while executing query.


### `getWorkItemCVSS` API
```java
@POST
@Path("/getWorkItemCVSS")
public static String getWorkItemCVSS(WorkItemObject workItemObject);
```

#### Arguments:
1. **`workItemObject`** (`WorkItemObject`) – Contains work item data.

#### Description:

Returns a work item CVSS vector for a specific combination of project UUID, component a vulnerability.

#### Response:

- **CVSS Vector(OK)**:
    - Query executed successfully.

- **""  (OK | ERROR)**:
    - No entry matches specified combination.
    - Error while creating or closing connection.
    - Error while executing query.


### `getConnection`
```java
private static Connection getConnection();
```

#### Description:

Creates a connection to the Postgres database.

#### Response:

- **Connection (OK)**:
    - Connection was successfully established.

- **throws ConnectionException**:
    - Error while creating or closing connection.

### `createAllTables`
```java
private static boolean createAllTables();
```

#### Description:

Creates tables needed for storing and accessing data.

#### Response:

- **True (OK)**:
    - All tables where successfully created.

- **False (ERROR)**:
    - All tables do not exist, error occurred while creating tables.

## Dependency-Track Front-end

## [FindingAudit](frontend-master/src/views/portfolio/projects/FindingAudit.vue)
#### Description:
The `FindingAudit` component was updated with several new features for creating Azure work items
and filling work item fields.

#### Fields:

- **`workItemName`** (`String`):

  The name of a work item. Default value is 'BUG_DT'


- **`prefix `** (`String`):

  The title prefix in a work item.


- **`title`** (`String`):

  The title of a work item. Default value is `Issue for vulnerability:  vulnId`


- **`tagsValue`** (`Object`):

  The array consisting of defined tags for a work item.


- **`priority`** (`String`):

  The priority of a work item.


- **`size`** (`String`):

  The size of a work item.


- **`assessmentLink`** (`String`):

  The link referencing to the previously created work item.


- **`selectedAssessmentCreation`** (`String`):

  The selected method for creating work items ( 'API' or 'URL')


- **`cvssV3Vector`** (`String`):

  The vector used in a work item.


- **`severity`** (`String`):

  The severity of a vector used in a work item.


- **`baseScore`** (`Number`):

  The base score of a vector used in a work item.


- **`exploitabilitySubScore`** (`Number`):

  The exploitability subscore of a vector used in a work item.


- **`impactSubScore`** (`Number`):

  The impact subscore a vector used in a work item.

#### Methods:

1. **`createAssessmentWithAPIMethod()`**

    - Can be only used when assessment creation method is set to 'API'.
    - Calls the back-end
      on path **api/custom/azure/createBug** to create an Azure work item and fill its fields with input values.
    - After calling the back-end, it calls `assessmentCreationAuditTrail()` for creating an entry in
      audit trail to record the assessment creation.
    - At the end of the function,`loadAssessmentLink()` is called for loading the link of the newly
      created work item.


2. **`createAssessmentWithURLMethod()`**

    - Can be only used when assessment creation method is set to 'URL'.
    - Calls the back-end on path
      **api/custom/postgres/getProjectInfo** in order to receive values for current organization name, project name and custom
      URL.
    - Constructs the link of a to-be-created work item using base URL, organization name, project name and query parameters.
    - After the link is constructed, the window in browser with a to-be-created work item is opened together with the modal `WorkItemIdModal`.


3. `createAssessmentLinkWithURLMethod()`

    - Can be only used when assessment creation method is set to 'URL'.
    - Calls the back-end on path
      **api/custom/postgres/getProjectInfo** in order to receive values for base URL, current organization name and project name.
    - Constructs the link of a to-be-created work item using base URL, organization name, project name and the ID of the
      previously created work item.
    - After the link is constructed, the back-end on path **api/custom/postgres/saveWorkItemURL** is called for
      storing the link into the database.
    - If the link is successfully stored, `assessmentCreationAuditTrail()` is called for creating an entry in
      audit trail to record the assessment creation.


4. **`loadAssessmentLink()`**

    - Calls the back-end on path **api/custom/postgres/getAzureURL** to get the link of the work item for the specified project UUID, component name and vulnerability ID.


5. **`loadAzureSettings()`**

    - Calls the back-end on path **api/custom/postgres/getProjectInfo** to get the current selected assessment
      creation method, prefix and tags.
    - Used for prefilling the fields for prefix and tags in `FindingAudit`.
    - Used for showing the assessment creation button (either 'API' or 'URL' button).


6. **`loadCvssV3Vector()`**

    - Calls the back-end on path **api/custom/postgres/getWorkItemCVSS** for getting the CvssV3 vector of the previously
      created work item.
    - Calls `retrieveCvssV3Score()` for calculating score and severity of the newly loaded vector.
    - Passes `passCvssV3Score()` as the parameter to `retrieveCvssV3Score()` in order to receive the event for updating the fields baseScore,
      exploitabilityScore and impactSubScore in the `FindingAudit` component.


7. **`assessmentCreationAuditTrail()`**

    - Calls `callRestEndpoint()` to create an audit trail entry for the new work item.


8. **`validateTags()`**
    - Replaces all single and double quotation marks with empty characters.

## [ProjectAzureSettings](frontend-master/src/views/portfolio/projects/ProjectAzureSettings.vue)

#### Description:

The `ProjectAzureSettings` component is a new component created to provide settings for Azure projects and work items.

#### Fields:

- **`organization`** (`String`):

  Name of the organization in Azure.


- **`alias`** (`String`):

  Name of the project in Azure.


- **`patExists`** (`Boolean`):

  Information, whether Personal Access Token was already set and is stored in the database.


- **`tagsValue`** (`Object`):

  The array consisting of defined tags for a work item.


- **`pat`** (`String`):

  The Personal Access Token specified in the input field.


- **`workItemName`** (`String`):

  The name of a work item. Default value is 'BUG_DT'


- **`prefix`** (`String`):

  The title prefix in a work item.


- **`baseURL`** (`String`):

  The base URL used for customizing links of work items.


- **`selectedAssessmentCreation`** (`String`):

  The selected method for creating work items ( 'API' or 'URL'). Default value is 'URL'.

#### Methods:

1. **`updateSettings()`**

    - Called when user presses the button 'Update'.
    - Calls `setAliasOrganizationSettings()` for storing the input values into the database.
    - If the assessment creation method was set to 'API', the following actions are performed:
        - Calls `doesPatExistInDatabase()` for showing the message for user, whether the Personal Access Token
          was previously set.
        - If the field for Personal Access Token is empty (user did not enter the value), show the popup message for user,
          whether the Personal Access Token was loaded from database.
        - If the field for Personal Access Token is not empty (user entered the value),
          `setPatOrganizationSettings()` is called for storing Personal Access Token into the database.


2. **`setAliasOrganizationSettings()`**

    - Calls the back-end on path **api/custom/postgres/saveAzureProjectInfo** for saving values from all input
      fields mapped to the component UUID.
    - After receiving the response from back-end, function emits an event for updating create assessment button in `FindingAudit` based on assessment
      creation method.


3. **`setPatOrganizationSettings()`**

    - Calls the back-end on path **api/custom/postgres/savePAT** to save Personal Access Token for a specific
      organization and username.


4. **`doesPatExistInDatabase()`**

    -  Calls the back-end on path **api/custom/postgres/accessTokenAssigned** for checking whether Personal Access
       Token was already set.
    -  Based on the result, text above Personal Access Token field is shown to inform user.


5. **`loadAzureProjectSettings()`**

    - Call the back-end on path **api/custom/postgres/getProjectInfo** for loading previous (if they have been set)
      values for all input fields, except for Personal Access Token.


6. **`validateTags()`**

    - Replaces all single and double quotation marks with empty characters.


## [CalculateNewSeverityModal](frontend-master/src/views/portfolio/vulnerabilities/CalculateNewSeverityModal.vue)

#### Description:

The component `CalculateNewSeverityModal` was created to adjust the CvssV3 vector, severity and the score computed from the vector, which
can be used in the assessment creation.

#### Fields:

Following fields are used for the same purposes as in `VulnerabilityDetailsModal`:

- **`primaryColor`**

- **`recessedColor`**

- **`criticalColor`**

- **`highColor`**

- **`mediumColor`**

- **`lowColor`**

- **`vulnerability`**

- **`cvssV3Vector`**

- **`cvssV3Score`**

- **`cvssV3Options`**

- **`columns`**

- **`options`**

New variable **`oldVulnerability`** was added to restore the last saved CvssV3Vector (in case newly constructed vector is not saved).

#### Methods:

Following functions are used for the same purposes as in `VulnerabilitiesDetailsModal`. They are
adjusted to function only for CvssV3 vectors.

1. **`onShow()`**
2. **`computedCvssV3Severity()`**
3. **`parseCvssV3Vector()`**
4. **`generateCvssV3Vector()`**
5. **`retrieveCvssV3Score()`**

    - Added new parameter action for customizing the function, which is called after the successful calculation of score.
    - The parameter is used for passing the command for
      emitting the event, when `FindingAudit` component loads the cvssV3 vector.


6. **`severityColor()`**
7. **`resetValues()`**

Following functions were added:

1. **`passCvssV3Score()`**

    - Emits the event for loading computed score values into corresponding fields in `FindingAudit`.
    - Used when `FindingAudit` is opened and the CvssV3 vector is loaded.


2. **`updateVulnerability()`**

    - Emits the event for loading computed score values into fields in `FindingAudit`.
    - Used when the calculator modal is submitted.

3. **`onHidden()`**

    - If `CalculateNewSeverityModal` is closed without saving the newly constructed vector, restore the original vector.

## [WorkItemIdModal](frontend-master/src/views/components/WorkItemIdModal.vue)

#### Description:

The component `WorkItemIdModal` was created for storing the ID of a work item created with URL method.

#### Fields:

- **`workItemId`**:

  The Azure ID of the work item.

#### Methods:

1. **`saveWorkItemURL()`**

    - If the ID field is not empty, emit the event, which contains the ID of a newly created work item.
    - The event calls `createAssessmentLinkWithURLMethod` to construct the link for the work item.

2. **`resetValues()`**

    - Reset the value of an ID input field.


## [CancelVerificationModal](frontend-master/src/views/components/CancelVerificationModal.vue)

#### Description:

The component `CancelVerificationModal` was created as a validation for canceling the work item creation with URL method.

#### Methods:

1. **`cancelThisModal()`**

    - Called when the user does not want to cancel the creation of a work item.
    - Emits events for closing `CancelVerificationModal` and showing `WorkItemIdModal`.


2. **`cancelWorkItem()`**

    - Called when the user wants to cancel the creation of a work item.
    - Emits the events for closing `CancelVerificationModal`, closing `WorkItemIdModal` and clearing the ID field in
      `WorkItemIdModal`.


## [URLSizeExceededModal](frontend-master/src/views/components/URLSizeExceededModal.vue)

#### Description:

The component `URLSizeExceededModal` was created as an error modal, shown when the user tries to create a work item using URL method
and enters an input, which constructs the URL longer than 3kB.


# PostgreSQL Database Documentation
All data needed for this integration are stored inside a PostgreSQL database. 

## Database Connection Details

- **Host:** `localhost`
- **Port:** `5432`
- **Database Name:** `dt_postgres`
- **User:** `dtrack`
- **Password:** `dtrack`

## Tables Overview

This database consists of four tables. Each section below describes the structure of an individual table, including its columns, data types, and purpose.

---

### Table 1: `PAT`

**Description:** Table to assign AzureDevOps access tokens to user and organization.

| Column Name    | Data Type  | Description                       |
|----------------|------------|-----------------------------------|
| `pat`          | `CHAR(84)` | AzureDevOps personal access token |
| `username`     | `type`     | Dependency-Track username         |
| `organization` | `type`     | AzureDevOps organization name     |

---

### Table 2: `PROJECTS`

**Description:** Table for storing Dependency-Track project settings.

| Column Name    | Data Type      | Description                                          |
|----------------|----------------|------------------------------------------------------|
| `UUID`         | `CHAR(52)`     | Dependency-Track unique project identifier           |
| `alias`        | `VARCHAR(50)`  | AzureDevOps project name                             |
| `organization` | `VARCHAR(50)`  | AzureDevOps organization associated with the project |
| `use_api`      | `BOOLEAN`      | Indicates wether work items are created with API     |
| `baseURL`      | `VARCHAR(255)` | AzureDevOps base URL                                 |
| `workItemName` | `VARCHAR(50)`  | Work item name in AzureDevOps                        |
| `tags`         | `VARCHAR(50)`  | Tags associated with the project                     |
| `prefix`       | `VARCHAR(50)`  | Prefix used in work item titles                      |

---

### Table 3: `WORKITEM`

**Description:** Table storing information about created work items.

| Column Name     | Data Type      | Description                                 |
|-----------------|----------------|---------------------------------------------|
| `ID`            | `INT`          | Unique identifier for the work item         |
| `vulnerability` | `VARCHAR(52)`  | Vulnerability ID                            |
| `component`     | `VARCHAR(52)`  | Component associated with the vulnerability |
| `project_UUID`  | `CHAR(52)`     | Dependency-Track unique project identifier  |
| `cvss_vector`   | `VARCHAR(120)` | Common Vulnerability Scoring System vector  |
| `azure_url`     | `VARCHAR(120)` | AzureDevOps URL referencing work item       |

---

### Table 4: `Organization`

**Description:** Table storing different organization names.

| Column Name    | Data Type     | Description                                          |
|----------------|---------------|------------------------------------------------------|
| `organization` | `VARCHAR(50)` | AzureDevOps organization associated with the project |

---


### Relations
![database_structure.png](docs-pictures/database_structure.png)


## Credits
This Dependency Track integration was made  as a part of a college class at Technical University of Košice. <br>
- Collaborators:
    - **Zora Mária Marcinová**
    - **Kristína Klára Mašlanková**
    - **Juraj Molčan**
    - **Martin Mormák**
    - **Vladimír Rusnák**