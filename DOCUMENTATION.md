# Documentation

This project extends Dependency-Track, a third-party component analysis tool, by introducing a new feature that allows users to create custom assessments for specific vulnerabilities. These assessments can then be sent to Azure DevOps by creating a new work item for each component vulnerability assessment.

## Assessment sending

Before sending an assessment, a specific work item template must be available in the user's Azure DevOps project.

There are two ways of creating a work item in Azure:
- Through the Azure DevOps API
- Through a customized URL for creating a new work item

[//]: # (The user can select their preferred method in the Azure Project Settings tab within a specific project in Dependency-Track.)

#### Azure DevOps API method

This method relies on an Azure Personal Access Token to send the assessment to Azure DevOps. Each project must have its own Personal Access Token, Azure DevOps organization, and the name of the corresponding project in Azure DevOps (or "alias") configured in the "Azure Project Settings" tab.

Once a custom assessment is created, the user can click the "Create Assessment (API)" button to send it to Azure DevOps.

#### New work item URL method

This method requires Azure DevOps organization, and the name of the corresponding project in Azure DevOps(or "alias") set in the "Azure Project Settings" tab.

After creating a custom assessment, the user can click the "Create Assessment (URL)" button to open a pre-filled new work item form in a separate tab.

To register a new work item in Dependency-Track, copy the ID of newly created work item and enter it in the corresponding field in modal, which is opened after pressing the "Create Assessment (URL)" button. 

#### Method comparison
| Azure DevOps API method                                       | Custom URL method                                                       |
|---------------------------------------------------------------|-------------------------------------------------------------------------|
| Requires a user's Personal Access Token to function           | Doesn't require a Personal Access Token                                 |
| Less secure - security risk of Personal Access Token exposure | More secure                                                             |
| Standard way of connecting services                           | Less standard way of connecting services                                |
| No query limits                                               | Has a query limit of 3kB - URL doesn't function if the limit is exceeded |
  

## Restrictions

### Azure DevOps API method

### New work item URL method

- Azure DevOps has a path size limitation of 3kB.

- There is no way to update an existing work item using the URL method.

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
Record class used for storing and accessing Azure DevOps project name and organization.
- Variables:
    - **organization: String** - Azure DevOps organization
    - **project: String**      - Azure DevOps project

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

#### [AzureDevOpsWorkItemService](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/core/AzureDevOpsWorkItemsService.java) **(needs renaming)**

#### [PayloadBuilder](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/core/PayloadBuilder.java)
Class for creating a String that represents JSON which is sent as payload when creating Azure DevOps work items. <br>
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
	- **organization: String** - Azure DevOps organization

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
    - **workItemID: String**      - ID of work item in Azure DevOps

#### [ProjectData](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/dataObjects/ProjectData.java)
Object used for storing and retrieving project data from database.
- Variables:
    - **UUID: String**          - project UUID
    - **azureAlias: String**    - project name in Azure DevOps
    - **organization: String**  - Azure DevOps organization


### [Exceptions](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/exceptions)
Contains custom exceptions used for error tracking.

#### [ConnectionException](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/exceptions/ConnectionException.java)
Exception used for cases when server could establish connection to Azure DevOps. <br>
Possible reasons for this exception:
- Incorrect PAT, organization or project name
- No internet connection
- Incorrect payload sent to Azure DevOps
- Azure DevOps work item configured incorrectly

### [Resources](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources)
Package containing main classes for managing added functionality.

#### [AzureResource](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources/AzureResource.java)

#### [DatabaseResource](dependency-track-master/src/main/java/org/dependencytrack/resources/custom/resources/DatabaseResource.java)

## Database

### ERD

![ERDDatabase.png](ERDDatabase.png)


## Frontend (frontend-master)



`openNewAzureWorkItem`
	Class: **FindingAudit**
	It creates a link to a URL for creating a new work item (Bug) in Azure DevOps.
	Automates the process of creating a work item in Azure DevOps with pre-filled information based on the current vulnerability the user is analyzing.

`createAssessment`
    Class: **FindingAudit**




## Credits
This Dependency Track integration was made  as a part of a college class at Technical University of Košice. <br>
- Collaborators:
  - **Zora Mária Marcinová**
  - **Kristína Klára Mašlanková**
  - **Juraj Molčan**
  - **Martin Mormák**
  - **Vladimír ./Rusnák**