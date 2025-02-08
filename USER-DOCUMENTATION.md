
This project extends DependencyTrack, a third-party component analysis tool, by introducing a new feature that allows users to create custom assessments for specific vulnerabilities. These assessments can then be sent to Azure DevOps by creating a new work item for each component vulnerability assessment.

## Prerequisites

### Azure work item template

Before using this project's features, you **MUST** create or modify a work item type with a template of specific fields listed below. Not doing so will result in your assessment not appearing in your Azure DevOps project.
Before using features, you **MUST** create or modify a work item type with a template of specific fields listed below. Not doing so will result in your assessment not appearing in your Azure DevOps project.

| Field name  | Field reference name | 
|-------------|--|
| Severity    | Microsoft.VSTS.Common.Severity |
| Size        | Microsoft.VSTS.Scheduling.Size |
| Priority    | Microsoft.VSTS.Common.Priority |
| Repro Steps | Microsoft.VSTS.TCM.ReproSteps |

The **Severity** field must have the following values available:
- 1 - Critical
- 2 - High
- 3 - Medium
- 4 - Low

The name of the work item type is arbitrary, but it must match the name which is set in DependencyTrack's Azure project settings.

## Features

### Azure project settings

Each project must first have its corresponding **Azure DevOps project** configured to enable the transfer of vulnerability assessments into new work items.

To configure your Azure DevOps settings, ensure that a project is already created in Dependency-Track. Then, navigate to **Projects** > \[your project name\] > **Azure Project Settings** tab.

![Azure project settings](docs-pictures/azure_project_settings.png)

#### Work item name

The **Work item name** field is the name of the specific work item type that will be created when a new assessment is sent to Azure DevOps.

#### Prefix and Tags

The **Prefix** and **Tags** fields define the default prefix and tags for vulnerability assessments in the specified project.

#### Azure URL

The **Azure Base URL**, **Organization**, and **Azure Project Name** fields together form the complete URL to your Azure DevOps project, where new work items will be created from your Dependency-Track project.

- **Azure Base URL** – The base URL of your Azure DevOps server. The default URL is `"dev.azure.com"`.
- **Organization** – The name of your Azure DevOps organization where your project is hosted.
- **Azure Project Name** – The name of your Dependency-Track project's corresponding Azure DevOps project.

#### Assessment Creation Method

Users can choose between two methods for transferring assessments to Azure DevOps:

1. **API Method** (Recommended)
    - Uses the Azure DevOps API to create new work items.
    - **Requires** the user's **Azure DevOps Personal Access Token (PAT)**, which can be entered in the **AzureDevOps PAT** field in Azure Project Settings tab.
    - This is the standard and most reliable method.

2. **URL Method**
    - Generates a custom URL for creating new work items based on user input.
    - Does **not require** a PAT.
    - Unlike the API method, this approach has limitation 3kB for the size of the user input.  

### Creating an assessment

To create your custom assessment for a specific component vulnerability, navigate to **Projects** > \[your project name\] > **Audit Vulnerabilities** tab, then unroll the vulnerability you'd like to assess.

There will be several fields available for custom assessment creation.

![Assessment fields](docs-pictures/assessment_fields.png)

#### Prefix
A title prefix. The initial value of this field is predefined in the Azure project settings but can be modified by the user.

#### Title
The work item title. By default, this field is set to **"Issue for vulnerability: "** followed by the vulnerability's CVE. The user can modify this value as needed.

#### Tags
Work item tags. The initial value is predefined in the Azure project settings but can be modified by the user.

#### Comment
A field for adding comments. When a new work item is created, the comment is displayed in the work item's **Repro Steps** section. Additionally, it automatically includes a suffix with DependencyTrack's address.

#### Size
Represents the size of the vulnerability.

#### Priority
Represents the priority of the vulnerability.

#### Details
Additional details about the vulnerability assessment. When a new work item is created, these details appear in the work item's **Repro Steps Investigation** field.

#### Severity Assessment Calculator
Users have the option recalculate the vulnerability's **CVSSv3 vector**, **CVSSv3 base score**, and **overall severity** according to the project's needs.


![Assessment fields](docs-pictures/calculator.png)


#### Work item link

After the work item is successfully created, a link to the newly created work item will appear in the bottom-left corner.