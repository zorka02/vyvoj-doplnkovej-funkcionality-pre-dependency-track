# Dependency-Track Front-end documentation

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


