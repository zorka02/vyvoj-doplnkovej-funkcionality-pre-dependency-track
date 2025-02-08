package org.dependencytrack.resources.custom.resources;

import alpine.server.auth.PermissionRequired;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import org.dependencytrack.auth.Permissions;
import org.dependencytrack.resources.custom.dataObjects.ProjectData;
import org.dependencytrack.resources.custom.dataObjects.AccessTokenObject;
import org.dependencytrack.resources.custom.dataObjects.WorkItemObject;
import org.dependencytrack.resources.custom.exceptions.AzureWorkItemException;
import org.dependencytrack.resources.custom.exceptions.ConnectionException;
import org.dependencytrack.resources.custom.exceptions.DatabaseException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * JAX-RS resources for database connectivity operations.
 *
 * @author Juraj Molčan
 */

@Path("/custom/postgres")
public class DatabaseResource {
    public static final String NO_DATABASE_CONNECTION = "Unable to establish connection to database";
    public static final String DANGEROUS_PAYLOAD = "Missing or potentially dangerous payload";


    private static boolean tablesExists = false;

    // #----------------------------#
    // | Section for insert queries |
    // #----------------------------#

    // Takes in object which contains project UUID, component,
    // vulnerability, CVSSv3 vector and Azure Devops url
    // Checks if table already contains a combination of
    // project UUID, component, vulnerability.
    // if:
    // Yes -> Updates the id CVSS vector and Azure Devops URL
    //        with values passed as argument
    // No  -> Inserts new entry into table with specified values
    // Returns:
    //        - OK - if work item was saved or updated
    //        - INTERNAL SERVER ERROR - otherwise

    @POST
    @Path("/saveWorkItemURL")
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public Response saveWorkItemURL(WorkItemObject workItemObject) {

        try {
            createAllTables();
        } catch (ConnectionException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(NO_DATABASE_CONNECTION).build();
        }

        String urlSubstring = workItemObject.azure_url();
        while(urlSubstring.charAt(urlSubstring.length() - 1) == '/') urlSubstring = urlSubstring.substring(0, urlSubstring.length() - 1);
        
        int workItemID = Integer.parseInt(urlSubstring.substring(urlSubstring.lastIndexOf('/') + 1));

        try {

            Connection con = getConnection();

            if(getWorkItemID(workItemObject) > 0) updateWorkItem(workItemObject,workItemID, con, workItemObject.azure_url());
            else insertWorkItem(workItemObject, workItemID, con, workItemObject.azure_url());

            con.close();

        }catch (SQLException | AzureWorkItemException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }catch (ConnectionException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(NO_DATABASE_CONNECTION).build();
        }

        return Response.status(Response.Status.OK).entity("Work item saved").build();
    }

    // Takes in object which project UUID, component,  vulnerability
    // CVSSv3 vector and an Azure Devops url
    // Checks if table already contains a combination of
    // project UUID, component, vulnerability.
    // if:
    // Yes -> Updates the id CVSS vector and Azure Devops URL
    //        with values passed as argument
    // No  -> Inserts new entry into table with specified values
    // Returns:
    //        - OK - if work item was saved or updated
    //        - throws AzureWorkItemException - otherwise

    public static void saveWorkItem(WorkItemObject workItemObject, int workItemID, String azureURL) throws AzureWorkItemException, ConnectionException {

        createAllTables();

        try {
            Connection con = getConnection();

            if(getWorkItemID(workItemObject) > 0) updateWorkItem(workItemObject, workItemID, con, azureURL);
            else insertWorkItem(workItemObject,workItemID, con, azureURL);

            con.close();

        } catch (SQLException e) {
            throw new AzureWorkItemException("Error while closing connection");
        }
    }

    private static void updateWorkItem(WorkItemObject workItemObject, int workItemID, Connection con, String azureURL) throws AzureWorkItemException {

        String query = "UPDATE WORKITEM SET id = ?, cvss_vector = ?, azure_url = ? WHERE vulnerability = ? AND component = ? AND project_UUID = ?";

        try {
            PreparedStatement statement = con.prepareStatement(query);
            statement.setInt(1, workItemID);
            statement.setString(2,workItemObject.cvss_vector());
            statement.setString(3, azureURL);

            statement.setString(4, workItemObject.vulnerability());
            statement.setString(5, workItemObject.component());
            statement.setString(6, workItemObject.projectUUID());

            statement.executeUpdate();
        }catch (SQLException e) {
            throw new AzureWorkItemException("Unable to update work item inside database");
        }
    }

    private static void insertWorkItem(WorkItemObject workItemObject, int workItemID, Connection con, String azureURL) throws AzureWorkItemException {

        String query = "INSERT INTO WORKITEM(ID,vulnerability, component, project_UUID, cvss_vector, azure_url) VALUES (?,?,?,?,?,?)";


        try {
            PreparedStatement statement = con.prepareStatement(query);

            statement.setInt(1, workItemID);
            statement.setString(2, workItemObject.vulnerability());
            statement.setString(3, workItemObject.component());
            statement.setString(4, workItemObject.projectUUID());
            statement.setString(5,workItemObject.cvss_vector());
            statement.setString(6, azureURL);

            statement.executeUpdate();

            con.close();

        }catch (SQLException e) {
            throw new AzureWorkItemException("Unable to save work item into database");
        }
    }

    // Takes in object which contains PAT, username and organization
    // Checks if table already contains a combination of username
    // and organization, if:
    // Yes -> Updates the PAT value with value passed in object
    // No  -> Inserts new entry into table with specified values
    // Returns:
    //        - OK - if access token was saved or updated
    //        - INTERNAL_SERVER_ERROR - otherwise

    @POST
    @Path("/savePAT")
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public Response saveAccessToken(AccessTokenObject accessTokenObject) {

        Response response = satisfiesConstraints(accessTokenObject.organization());
        if(response != null) return response;

        if(invalidValues(accessTokenObject) || accessTokenObject.pat().isBlank()) return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(DANGEROUS_PAYLOAD).build();

        String query;
        try {

            if(accessTokenAssigned(accessTokenObject)) query = "UPDATE PAT SET PAT = ? WHERE username = ? AND organization = ?";
            else query = "INSERT INTO PAT(pat,username,organization) VALUES (?,?,?)";

            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, accessTokenObject.pat());
            statement.setString(2, accessTokenObject.username());
            statement.setString(3, accessTokenObject.organization());

            statement.executeUpdate();

            con.close();

        }catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }catch (ConnectionException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(NO_DATABASE_CONNECTION).build();

        }

        if(query.contains("UPDATE"))return Response.status(Response.Status.OK).entity("Updated access token").build();
        return Response.status(Response.Status.OK).entity("Saved access token").build();
    }

    // Takes in object which contains UUID, Azure alias and organization
    // Checks if table already contains specified UUID. If:
    // Yes -> Updates the alias, organization, base URL work item name
    //        tags, prefix and use api values with values passed in object
    // No  -> Inserts new entry into table with specified values
    // Returns:
    //        - OK - if values were saved or updated
    //        - INTERNAL_SERVER_ERROR - otherwise

    @POST
    @Path("/saveAzureProjectInfo")
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public Response saveProjectData(ProjectData projectData) {

        Response response = satisfiesConstraints(projectData.organization());
        if(response != null) return response;

        if(invalidProjectValues(projectData)) return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(DANGEROUS_PAYLOAD).build();

        String query;
        try {

            if(organizationPairExists(projectData)) query = "UPDATE projects SET alias = ?, baseURL = ?, workItemName = ?, organization = ?, use_api = ?, tags = ?, prefix = ?  WHERE UUID = ?";
            else query = "INSERT INTO projects(alias, baseURL, workItemName, organization, use_api, tags, prefix, UUID) VALUES (?,?,?,?,?,?,?,?)";

            Connection con = getConnection();

            String baseURL;
            if(projectData.baseURL().contains("https://")) baseURL = projectData.baseURL().replace("https://","");
            else baseURL = projectData.baseURL();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, projectData.azureAlias());
            statement.setString(2, baseURL);
            statement.setString(3, projectData.workItemName());
            statement.setString(4, projectData.organization());
            statement.setBoolean(5, projectData.useApi());
            statement.setString(6, projectData.tags());
            statement.setString(7, projectData.prefix());
            statement.setString(8, projectData.UUID());

            statement.executeUpdate();

            con.close();

        }catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }catch (ConnectionException e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(NO_DATABASE_CONNECTION).build();
        }

        if(query.contains("UPDATE"))return Response.status(Response.Status.OK).entity("Updated project information").build();
        return Response.status(Response.Status.OK).entity("Saved project information").build();
    }

    // Takes organization name
    // Checks if organization table already contains
    // said organization
    // if:
    // Yes -> nothing happens
    // No  -> Inserts new entry into table with specified value
    // Returns:
    //        - throws DatabaseException - error occurred while inserting organization
    //          or organization has unsafe characters

    private static void insertOrganizationIfNotExists(String organization) throws DatabaseException, ConnectionException {

        if(hasUnsafeCharacters(organization) ) throw new DatabaseException(DANGEROUS_PAYLOAD);
        else if(organizationExists(organization)) return;

        String query = "INSERT INTO organization(organization_name) VALUES (?)";

        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, organization);

            statement.executeUpdate();

            con.close();

        }catch (SQLException e ){
            throw new DatabaseException("Unable to insert organization");
        }
    }

    // #---------------------------------------#
    // | Section to check for existing records |
    // #---------------------------------------#

    // Takes in object with UUID, Azure alias and organization
    // Checks if the UUID has already assigned organization
    // and Azure Devops alias.
    // Returns:
    //         - true if entry exists,
    //         - false otherwise.

    private static boolean organizationPairExists(ProjectData projectData) throws ConnectionException {

        String query = "SELECT alias FROM projects WHERE UUID = ?";

        boolean exists;
        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, projectData.UUID());


            ResultSet rs = statement.executeQuery();
            exists = rs.next();

            con.close();

        }catch (SQLException e) {
            return false;
        }

        return exists;
    }

    // Takes in organization name to find in database
    // Checks if entry with organization name exists
    // Returns:
    //         - true if entry exists,
    //         - false otherwise.

    private static boolean organizationExists(String organization) throws ConnectionException {

        String query = "SELECT organization_name FROM organization WHERE organization_name = ?";

        boolean exists;
        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, organization);

            ResultSet rs = statement.executeQuery();
            exists = rs.next();

            con.close();

        }catch (SQLException e) {
            return false;
        }

        return exists;
    }

    // Takes in username and organization
    // Checks if the combination of username and
    // organization has assigned PAT.
    // Returns:
    //         - true if entry exists,
    //         - false otherwise.

    @POST
    @Path("/accessTokenAssigned")
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public boolean accessTokenAssigned(AccessTokenObject accessTokenObject) {

        String query = "SELECT username FROM PAT WHERE username = ? AND organization = ?";

        boolean exists;
        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, accessTokenObject.username());
            statement.setString(2, accessTokenObject.organization());

            ResultSet rs = statement.executeQuery();
            exists = rs.next();

            con.close();

        }catch (SQLException  | ConnectionException e) {
            return false;
        }

        return exists;
    }



    // #----------------------------#
    // | Section for select queries |
    // #----------------------------#

    // Takes in workItemObject containing project UUID
    //  component and vulnerability.
    // Checks if the combination of variables exists in
    // work item table.
    // Returns:
    //         - -2 if an exception occurred
    //         - -1 if no ID exists for specified combination
    //         - ID of specified work item

    public static int getWorkItemID(WorkItemObject workItemObject) throws ConnectionException {

        String projectUUID = workItemObject.projectUUID();
        String component = workItemObject.component();
        String vulnerability = workItemObject.vulnerability();

        if(!createAllTables()) return -2;

        try {
            String query = "SELECT ID FROM WORKITEM WHERE project_UUID = ? AND component = ? AND vulnerability = ?";

            Connection con = getConnection();
            PreparedStatement statement = con.prepareStatement(query);

            statement.setString(1, projectUUID);
            statement.setString(2, component);
            statement.setString(3, vulnerability);

            ResultSet rs = statement.executeQuery();

            if (!rs.next()) return -1;

            int id = rs.getInt("ID");

            rs.close();
            con.close();

            return id;
        }catch (SQLException e) {
            return -2;
        }

    }

    // Takes in username and organization that is associated
    // with a PAT. Checks if the combination of username and
    // organization has already assigned PAT.
    // Returns:
    //         - NULL if no PAT exists for specified combination
    //         - Personal access token otherwise

    public static String getAccessToken(String username, String organization) throws DatabaseException, ConnectionException {

        createAllTables();

        if(hasUnsafeCharacters(username)) return null;

        String query = "SELECT PAT FROM PAT WHERE username = ? AND organization = ? LIMIT 1";

        try{
            Connection con = getConnection();
            PreparedStatement statement = con.prepareStatement(query);

            statement.setString(1, username);
            statement.setString(2, organization);

            ResultSet rs = statement.executeQuery();

            rs.next();

            String pat = rs.getString("PAT");

            rs.close();
            con.close();

            return pat;
        }catch (SQLException e){
            int errorCode = e.getErrorCode();

            if(errorCode == 0) throw new DatabaseException("No access token found");
            throw new DatabaseException("Error while getting access token: "+ e.getMessage() + "\nError code: " + e.getErrorCode()  );
        }
    }

    @POST
    @Path("/getWorkItemCreationMethod/{projectUUID}")
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public static String getWorkItemCreationMethod(@PathParam("projectUUID") String projectUUID) {

        String query = "SELECT use_api FROM PROJECTS WHERE UUID = ? LIMIT 1";

        boolean useApi;
        try {
            Connection con = getConnection();
            PreparedStatement statement = con.prepareStatement(query);

            statement.setString(1, projectUUID);

            ResultSet rs = statement.executeQuery();

            rs.next();

            useApi = rs.getBoolean(1);

            rs.close();
            con.close();

            if(useApi) return "API";
            else return "URL";

        }catch (SQLException | ConnectionException ignore) {
            return "";
        }
    }

    // Takes in project UUID
    // Executes query that find organization and
    // project name in Azure devops that belongs
    // to specified UUID.
    // Returns:
    //         - ProjectData object if match was found
    //         - Empty ProjectData of no match was found

    @POST
    @Path("/getProjectInfo/{projectUUID}")
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public static ProjectData getProjectInfo(@PathParam("projectUUID") String projectUUID) {

        String query = "SELECT * FROM PROJECTS WHERE UUID = ? LIMIT 1";

        String UUID, baseURL, organization, alias, prefix, tags, workItemName;

        boolean useApi;

        try {
            Connection con = getConnection();
            PreparedStatement statement = con.prepareStatement(query);

            statement.setString(1, projectUUID);

            ResultSet rs = statement.executeQuery();

            rs.next();

            UUID = rs.getString("UUID");
            baseURL = rs.getString("baseURL");
            workItemName = rs.getString("workItemName");
            organization = rs.getString("organization");
            alias = rs.getString("alias");
            prefix = rs.getString("prefix");
            tags = rs.getString("tags");

            useApi = rs.getBoolean("use_api");

            rs.close();
            con.close();

        }catch (SQLException | ConnectionException ignore) {
            return new ProjectData(projectUUID,"","","","","","",false);
        }

        return new ProjectData(UUID,baseURL,workItemName,alias,organization,prefix,tags,useApi);
    }

    @POST
    @Path("/getAzureURL")
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public static String getAzureItemURL(WorkItemObject workItemObject) {

        String query = "SELECT azure_url FROM WORKITEM WHERE project_UUID = ? AND component = ? AND vulnerability = ?";

        return getWorkItemColumnValue(workItemObject, query);
    }

    @POST
    @Path("/getWorkItemCVSS")
    @PermissionRequired(Permissions.Constants.VULNERABILITY_ANALYSIS)
    public static String getWorkItemCVSS(WorkItemObject workItemObject) {

        String query = "SELECT cvss_vector FROM WORKITEM WHERE project_UUID = ? AND component = ? AND vulnerability = ?";

        return getWorkItemColumnValue(workItemObject, query);
    }

    private static String getWorkItemColumnValue(WorkItemObject workItemObject, String query) {
        String url;
        try{
            Connection con = getConnection();
            PreparedStatement statement = con.prepareStatement(query);

            statement.setString(1, workItemObject.projectUUID());
            statement.setString(2, workItemObject.component());
            statement.setString(3, workItemObject.vulnerability());

            ResultSet rs = statement.executeQuery();

            rs.next();

            url = rs.getString(1);

            rs.close();
            con.close();

            return url;

        }catch (SQLException | ConnectionException ignore) {
            return "";
        }
    }



    // #----------------------------#
    // | Section for database setup |
    // #----------------------------#

    // Returns connection to the database used for storing
    // information needed for storing PAT and project info.

    private static Connection getConnection() throws ConnectionException {
        String password = "dtrack";
        String username = "dtrack";
        String url = "jdbc:postgresql://postgres:5432/dt_postgres";

        try{
            return DriverManager.getConnection(url, username, password);

        }catch (SQLException e){
            int errorCode = e.getErrorCode();

            if(errorCode == 0) throw new ConnectionException("Cannot connect to database");
            throw new ConnectionException("Error while connecting to database: "+ e.getMessage() + "\nError code: " + e.getErrorCode()  );
        }
    }

    // Creates all tables needed for storing and retrieving data

    private static boolean createAllTables() throws ConnectionException {
        if(tablesExists) return true;

        List<String> notCreatedTables = new ArrayList<>();
        try{
            createOrganizationTable();
        }catch (SQLException ignore){
            notCreatedTables.add("organization");
        }

        try{
            createAccessTokenTable();
        }catch (SQLException ignore){
            notCreatedTables.add("access token");
        }

        try{
            createProjectInfoTable();
        }catch (SQLException ignore){
            notCreatedTables.add("project info");
        }

        try{
            createWorkItemTable();
        }catch (SQLException ignore){
            notCreatedTables.add("work item");
        }

        if(!notCreatedTables.isEmpty())
            return false;


        tablesExists = true;
        return true;
    }

    // Checks if specific table exists, if not
    // executes query that creates that table
    private static void createIfNotExists(String TABLE_EXISTS, String CREATE_TABLE) throws ConnectionException, SQLException {

        Connection con = getConnection();

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(TABLE_EXISTS);

        rs.next();
        boolean exists = rs.getBoolean(1);
        rs.close();

        if(!exists) st.executeQuery(CREATE_TABLE);

        con.close();
    }

    // Contains 2 queries:
    // 1. Query for Checking if organization table exists
    // 2. Query for creating organization table
    // -------------------------------------------------
    // Table name: ORGANIZATION
    // Column 1: organization_name   | VARCHAR(50)
    // PRIMARY KEY (organization_name)

    private static void createOrganizationTable() throws ConnectionException, SQLException {

        if(tablesExists) return;

        String TABLE_EXISTS = "SELECT EXISTS (" +
                "   SELECT FROM information_schema.tables " +
                "   WHERE  table_schema = 'public'" +
                "   AND    table_name   = 'organization'" +
                "   );";

        String CREATE_TABLE = "CREATE TABLE ORGANIZATION("
                + "organization_name VARCHAR(50) NOT NULL PRIMARY KEY"
                + ");";

        createIfNotExists(TABLE_EXISTS, CREATE_TABLE);
    }


    // Contains 2 queries:
    // 1. Query for Checking if access token table exists
    // 2. Query for creating access token table
    // -------------------------------------------------
    // Table name: PAT
    // Column 1: PAT          | CHAR(84)
    // Column 2: username     | VARCHAR(50)
    // Column 3: organization | VARCHAR(50)
    // PRIMARY KEY (username,organization)
    // FOREIGN KEY(organization) REFERENCES ORGANIZATION(organization_name)

    private static void createAccessTokenTable() throws ConnectionException, SQLException {

        if(tablesExists) return;

        String TABLE_EXISTS = "SELECT EXISTS (" +
                "   SELECT FROM information_schema.tables " +
                "   WHERE  table_schema = 'public'" +
                "   AND    table_name   = 'pat'" +
                "   );";

        String CREATE_TABLE = "CREATE TABLE PAT("
                + "PAT VARCHAR(84) NOT NULL,"
                + "username VARCHAR(50) NOT NULL,"
                + "organization VARCHAR(50) NOT NULL," +
                "PRIMARY KEY(username,organization)," +
                "FOREIGN KEY(organization) REFERENCES ORGANIZATION(organization_name));";

        createIfNotExists(TABLE_EXISTS, CREATE_TABLE);
    }

    // Contains 2 queries:
    // 1. Query for Checking if project info table exists
    // 2. Query for creating project info table
    // -------------------------------------------------
    // Table name: PROJECTS
    // Column 1: UUID         | CHAR(52)
    // Column 2: baseURL      | VARCHAR(255)
    // Column 3: alias        | VARCHAR(50)
    // Column 4: organization | VARCHAR(50)
    // Column 5: use_api      | BOOLEAN
    // Column 6: workItemName | VARCHAR(50)
    // Column 7: tags         | VARCHAR(50)
    // Column 8: prefix       | VARCHAR(50)
    // PRIMARY KEY (UUID)
    // FOREIGN KEY(organization) REFERENCES ORGANIZATION(organization_name)

    private static void createProjectInfoTable() throws ConnectionException, SQLException {

        if(tablesExists) return;

        String TABLE_EXISTS = "SELECT EXISTS (" +
                "   SELECT FROM information_schema.tables " +
                "   WHERE  table_schema = 'public'" +
                "   AND    table_name   = 'projects'" +
                "   );";

        String CREATE_TABLE = "CREATE TABLE PROJECTS("
                + "UUID CHAR(52) NOT NULL PRIMARY KEY,"
                + "baseURL VARCHAR(255) NOT NULL,"
                + "workItemName VARCHAR(50) NOT NULL,"
                + "alias VARCHAR(50) NOT NULL,"
                + "organization VARCHAR(50) NOT NULL,"
                + "use_api BOOLEAN DEFAULT TRUE,"
                + "tags VARCHAR(255),"
                + "prefix VARCHAR(50),"
                + "FOREIGN KEY(organization) REFERENCES ORGANIZATION(organization_name));";

        createIfNotExists(TABLE_EXISTS, CREATE_TABLE);
    }

    // Contains 2 queries:
    // 1. Query for Checking if work item table exists
    // 2. Query for creating work item table
    // -------------------------------------------------
    // Table name: WORKITEM
    // Column 1: ID             | INT
    // Column 2: vulnerability  | VARCHAR(52)
    // Column 3: component      | VARCHAR(52)
    // Column 4: project_UUID   | CHAR(52)
    // Column 5: cvss_vector    | VARCHAR(120)
    // Column 6: azure_url      | VARCHAR(120)
    // PRIMARY KEY (vulnerability,component,project_UUID)
    // FOREIGN KEY(project_UUID) REFERENCES PROJECT(UUID)

    private static void createWorkItemTable() throws ConnectionException, SQLException {

        if(tablesExists) return;

        String TABLE_EXISTS = "SELECT EXISTS (" +
                "   SELECT FROM information_schema.tables " +
                "   WHERE  table_schema = 'public'" +
                "   AND    table_name   = 'workitem'" +
                "   );";

        String CREATE_TABLE = "CREATE TABLE WORKITEM("
                + "ID INT NOT NULL ,"
                + "vulnerability VARCHAR(52) NOT NULL,"
                + "component VARCHAR(52) NOT NULL,"
                + "project_UUID CHAR(52) NOT NULL,"
                + "cvss_vector VARCHAR(120) NOT NULL,"
                + "azure_url VARCHAR(120),"
                + "PRIMARY KEY(vulnerability,component,project_UUID),"
                + "FOREIGN KEY(project_UUID) REFERENCES PROJECTS(UUID));";

        createIfNotExists(TABLE_EXISTS, CREATE_TABLE);
    }



    // #------------------------#
    // | Section for validation |
    // #------------------------#

    private Response satisfiesConstraints(String organization) {
        try{
            createAllTables();
        }catch(ConnectionException e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        try{
            insertOrganizationIfNotExists(organization);
        }catch (DatabaseException | ConnectionException e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        return null;
    }

    private static boolean invalidProjectValues(ProjectData projectData){
        if(hasUnsafeCharacters(projectData.UUID())) return true;
        else if(hasUnsafeCharacters(projectData.azureAlias())) return true;
        else return hasUnsafeCharacters(projectData.organization());
    }

    private static boolean invalidValues(AccessTokenObject accessTokenObject) {
        if(hasUnsafeCharacters(accessTokenObject.pat())) return true;
        else if(hasUnsafeCharacters(accessTokenObject.username())) return true;
        else return hasUnsafeCharacters(accessTokenObject.organization());
    }

    private static boolean hasUnsafeCharacters(String stringToVerify){
        if(stringToVerify == null || stringToVerify.isEmpty()) return false;

        String regex = "[,<>;']";
        return Pattern.compile(regex).matcher(stringToVerify).find();
    }

}
