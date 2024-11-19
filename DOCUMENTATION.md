# Documentation

## General setup

## Backend (dependency-track-master)
All additions created for our project can be found in the **[custom](dependency-track-master/src/main/java/org/dependencytrack/resources/custom)** folder.

### [Common](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/common)
This package contains common object used in multiple classes.

#### [FieldValuePair](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/common/FieldValuePair.java)
Record class used for storing and accessing fields and their respective values used in [PayloadBuilder](#PayloadBuilder) 
- Variables:
    - **fieldName: String**  - field name used in JSON
    - **fieldValue: String** - value assigned to field in JSON

#### [ProjectOrganizationPair](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/common/ProjectOrganizationPair.java)
Record class used for storing and accessing Azure Devops project name and organization.
- Variables:
    - **organization: String** - Azure Devops organization
    - **project: String**      - Azure Devops project

#### [Severity](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/common/Severity.java)
Enumeration class containing values symbolizing severity which is assigned in DT. <br>
Predefined values have assigned integer and a string value.<br> 
Defined values:
- **CRITICAL**(1, "1 - Critical"),
- **HIGH**(2, "2 - High"),
- **MEDIUM**(3, "3 - Medium"),
- **LOW**(4, "4 - Low"),
- **UNASSIGNED**(5, "Unassigned"),
- **UNDEFINED**(-1, "UNDEFINED");


Functions:
- **static String getSeverityStringByInt(int severityValue);**
  - returns assigned string value or "UNDEFINED"
- **static Severity getSeverityByInt(int severityValue);**
  - returns enum value or UNDEFINED  


### [Core](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/core)

#### [AzureDevopsWorkItemService](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/core/AzureDevOpsWorkItemsService.java) **(needs renaming)**

#### [PayloadBuilder](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/core/PayloadBuilder.java)
Class for creating a String that represents JSON which is sent as payload when creating Azure Devops work items. <br>
- Functions:
  - **static String buildPayload(List\<[FieldValuePair](#FieldValuePair)\> fieldValuePairList);**


### [DataObjects](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects)
This package contains all objects used in sending and receiving data from and to frontend. <br> 
All the present classes are records, hence they do not implement any custom methods. 

#### [AccessTokenObject](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects/AccessTokenObject.java)
Object used for storing and retrieving personal access tokens from database.
- Variables:
	- **pat: String**          - personal access token bound to organization
	- **username: String**     - username of logged user
	- **organization: String** - Azure Devops organization

#### [AnalysisObject](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects/AnalysisObject.java)
Object used for carrying information about performed analysis.
- Variables:
    - **project: String**         - project UUID  
    - **component: String**       - name of affected component  
    - **vulnerability: String**   - CVE of found vulnerability
    - **analysisDetails: String** - user written details
    - **comment: String**         - user written comment
    - **cvssV3Vector: String**    - CVSS vector describing vulnerability 
    - **severity: String**        - severity of vulnerability
    - **username: String**        - username of logged user
    - **workItemID: String**      - ID of work item in Azure Devops

#### [ProjectData](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects/ProjectData.java)
Object used for storing and retrieving project data from database.
- Variables:
    - **UUID: String**          - project UUID
    - **azureAlias: String**    - project name in Azure Devops
    - **organization: String**  - Azure Devops organization


### [Exceptions](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/exceptions)
Contains custom exceptions used for error tracking.

#### [ConnectionException](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/exceptions/ConnectionException.java)
Exception used for cases when server could establish connection to Azure Devops. <br>
Possible reasons for this exception:
- Incorrect PAT, organization or project name
- No internet connection
- Incorrect payload sent to Azure Devops
- Azure Devops work item configured incorrectly

### [Resources](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources)
Package containing main classes for managing added functionality.

#### [AzureResource](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources/AzureResource.java)

#### [DatabaseResource](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources/DatabaseResource.java)


## Frontend (frontend-master)
`openNewAzureWorkItem`
	Class: **FindingAudit**
	It creates a link to a URL for creating a new work item (Bug) in Azure DevOps.
	Automates the process of creating a work item in Azure DevOps with pre-filled information based on the current vulnerability the user is analyzing.

`createAssessment`
    Class: **FindingAudit**




## Credits
This Dependency Track integration was made in as a part of a collage class at Technical University of Košice. <br>
- Collaborators:
  - **Zora Mária Marcinová**
  - **Kristína Klára Mašlanková**
  - **Juraj Molčan**
  - **Martin Mormák**
  - **Vladimír Rusnák**