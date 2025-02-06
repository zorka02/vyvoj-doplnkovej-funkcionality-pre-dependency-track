## DependencyTrack Api-Server documentation

### [Common](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/common)

#### [FieldValuePair.java](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/common/FieldValuePair.java)

###### #Description:
The `FieldValuePair` class represents a key-value pair where:

- **Field Name**: The name of the field.
- **Field Value**: The value associated with the field.

###### #Fields:
- **`fieldName`** (`String`):  
  The name of the field. This field is final and cannot be changed once initialized.

- **`fieldValue`** (`String`):  
  The value associated with the field. This field can be updated using a setter method.

###### #Constructors:
1. **`FieldValuePair(String fieldName, String fieldValue)`**  
   Creates an instance of the `FieldValuePair` class with the specified field name and value.

    - **Parameters:**
        - `fieldName` - The name of the field.
        - `fieldValue` - The value associated with the field.

###### #Methods:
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

###### #Description:
The `Severity` enum represents different severity levels of a vulnerability and maps between two representations:
- **Dependency-Track severity** (`DTseverityString`)
- **Azure DevOps severity** (`AzureSeverityString`)

###### #Enum Constants:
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


###### #Fields:
1. **`AzureSeverityString`** (`String`)  
   The Azure DevOps severity string associated with the enum constant.

2. **`DTseverityString`** (`String`)  
   The Dependency-Track severity string associated with the enum constant.


###### #Constructor:
**`Severity(String DTseverityString, String AzureSeverityString)`**  
Initializes the severity level with the given Dependency-Track and Azure DevOps severity strings.

- **Parameters:**
    - `DTseverityString`: The Dependency-Track severity representation.
    - `AzureSeverityString`: The Azure DevOps severity representation.

###### #Methods:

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
    - An error occurred while processing the request, such as a Azure DevOps connection issue.

### `updateAzureDevOpsIssue`
```java
public static void updateAzureDevOpsIssue(WorkItemObject workItemObject,String baseURL,String organization, String project, String pat, Integer workItemID, List<FieldValuePair> fieldValuePairList) throws ConnectionException, AzureWorkItemException;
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

This endpoint create HTTP request to update work item in Azure DevOps.


#### Response:

- **HTTP Status 200 (OK)**:
    - The work item was successfully updated.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as a Azure DevOps connection issue.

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
This endpoint create HTTP request to get data from existing work item in Azure DevOps adn update FieldValue object.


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
Custom exception that extends the standard Java `Exception` class. It is designed to handle errors related to the inability to connect to postgres database.

###### Features:
- Provides constructors to create an exception with a custom error message.
- Allows inclusion of a cause to provide additional context for the error.

#### [`DatabaseException.java`](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/exceptions/DatabaseException.java)
###### Description:
Custom exception that extends the standard Java `Exception` class. It is designed to handle errors specific to database operations like saving and reading data from and tu postgres database.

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
    - An error occurred while processing the request, such as a Azure DevOps connection issue.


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

This function create new a work item in Azure DevOps.

#### Response:

- **HTTP Status 200 (OK)**:
    - The work item was successfully created.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as a Azure DevOps connection issue.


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

This function update existing work item in Azure DevOps suing their ID.

#### Response:

- **HTTP Status 200 (OK)**:
    - The work item was successfully updated.

- **HTTP Status 500 (Internal Server Error)**:
    - An error occurred while processing the request, such as a Azure DevOps connection issue.

### `getFieldValuePairs`
```java
private static List<FieldValuePair> getFieldValuePairs(AnalysisObject analysisObject);
```

#### Arguments:
1. **`analysisObject`** (`AnalysisObject`) – Contains work item data to be used for converting to FieldValue pair.

#### Description:

This function convert AnalysisObject to list of FieldValue pairs

#### Response:

- List od combinations Azure DevOps field names with their values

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

This function create repro steps table

#### Response:

- HTML table as string

### [DatabaseResource](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources/DatabaseResource.java)
Class for functions that create maintain and execute queries on postgres database. All API endpoints in this class start with `custom/postgres`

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
    - The username and organization has PAT assigned.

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

Check if a combination of project UUID, component and vulnerability has a assigned work item ID.

- **If combination exists:**
    - returns work item ID.

- **If combination does not exist:**
    - returns -1 to indicate no result was found.

#### Response:

- **Work item ID (OK)**:
    - The work item was successfully saved or updated.

- **-1 (OK)**:
    - No work item was assigned for the specific combination provided.

- **-2 (ERROR)**:
    - An error occurred while executing select query or there was a error while creating tables.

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

Check if a combination of username and organization has a PAT assigned.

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

Return method of work item creation.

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

Creates a connection to the postgres database.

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
