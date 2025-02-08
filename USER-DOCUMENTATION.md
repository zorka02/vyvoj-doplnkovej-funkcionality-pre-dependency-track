# User documentation

This project extends Dependency-Track, a third-party component analysis tool, by introducing a new feature that allows users to create custom assessments for specific vulnerabilities. 

These assessments can then be sent to Azure DevOps by creating a new work item for each component vulnerability assessment.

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

The name of the work item type is arbitrary, but it must match the name which is set in Dependency-Track's Azure project settings.

## Assessment sending

There are two ways of creating a work item from our Dependency-Track extension:
- Through the Azure DevOps API
- Through a customized URL for creating a new work item

#### Azure DevOps API method

This method relies on an Azure Personal Access Token (PAT) to send the assessment to Azure DevOps. Each project must have its own Personal Access Token, Azure DevOps organization, and the name of the corresponding project in Azure DevOps (or "alias") configured in the "Azure Project Settings" tab.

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
- **Azure Project Name** – The name of your Azure DevOps project where the new work items will be created.

   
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
A field for adding comments. When a new work item is created, the comment is displayed in the work item's **Repro Steps** section. Additionally, it automatically includes a suffix with Dependency-Track's address.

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

## Credits
This Dependency Track integration was made  as a part of a college class at Technical University of Košice. <br>
- Collaborators:
   - **Zora Mária Marcinová**
   - **Kristína Klára Mašlanková**
   - **Juraj Molčan**
   - **Martin Mormák**
   - **Vladimír ./Rusnák**