
This project extends Dependency-Track, a third-party component analysis tool, by introducing new features that allow users to create custom assessments for specific vulnerabilities. These assessments can then be sent to Azure DevOps by creating a new work item for each component vulnerability assessment.

## Prerequisites

Before using features, you **MUST** create or modify a work item type with a template of specific fields listed below. Not doing so will result in your assessment not appearing in your Azure DevOps project.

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
- **Azure Project Name** – The name of your Dependency-Track project corresponding Azure DevOps project.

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