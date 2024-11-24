package org.dependencytrack.resources.custom.resources;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import org.dependencytrack.resources.custom.dataObjects.ProjectData;
import org.dependencytrack.resources.custom.dataObjects.AccessTokenObject;
import org.dependencytrack.resources.custom.common.ProjectOrganizationPair;
import org.dependencytrack.resources.custom.dataObjects.WorkItemObject;
import org.dependencytrack.resources.custom.exceptions.AzureWorkItemException;

import java.sql.*;
import java.util.regex.Pattern;

/**
 * JAX-RS resources for database connectivity operations.
 *
 * @author Juraj Molčan
 */

@Path("/custom/postgres")
public class DatabaseResource {

    //TODO: Add necessary permissions

    private static boolean tablesExists = false;

    // #----------------------------#
    // | Section for insert queries |
    // #----------------------------#

    // Takes in object which contains PAT, username and organization
    // Checks if table already contains a combination of username
    // and organization, if:
    // Yes -> Updates the PAT value with value passed in object
    // No  -> Inserts new entry into table with specified values
    // Returns:
    //        - OK - if access token was saved or updated
    //        - INTERNAL_SERVER_ERROR - otherwise

    public static void saveWorkItem(WorkItemObject workItemObject, int workItemID) throws AzureWorkItemException {

        try{
            createAllTables();
        }catch(SQLException e){
            throw new AzureWorkItemException("Error while creating tables");
        }

        String query = "INSERT INTO WORKITEM(ID,vulnerability,component,project_UUID) VALUES (?,?,?,?)";

        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setInt(1, workItemID);
            statement.setString(2, workItemObject.vulnerability());
            statement.setString(3, workItemObject.component());
            statement.setString(4, workItemObject.projectUUID());

            statement.executeUpdate();

            con.close();

        }catch (SQLException e) {
            throw new AzureWorkItemException("Error while inserting entity into table: " + e.getMessage());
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
    public Response saveAccessToken(AccessTokenObject accessTokenObject) {

        try{
            createAllTables();
            insertOrganizationIfNotExists(accessTokenObject.organization());
        }catch(SQLException e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        if(invalidValues(accessTokenObject)) return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Missing or potentially dangerous payload").build();

        String query;

        if(accessTokenExists(accessTokenObject)) query = "UPDATE PAT SET PAT = ? WHERE username = ? AND organization = ?";
        else query = "INSERT INTO PAT(pat,username,organization) VALUES (?,?,?)";

        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, accessTokenObject.pat());
            statement.setString(2, accessTokenObject.username());
            statement.setString(3, accessTokenObject.organization());

             statement.executeUpdate();

            con.close();

        }catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Access token saved").build();
    }

    // Takes in object which contains UUID, Azure alias and organization
    // Checks if table already contains specified UUID. If:
    // Yes -> Updates the alias and organization values with values passed in object
    // No  -> Inserts new entry into table with specified values
    // Returns:
    //        - OK - if values were saved or updated
    //        - INTERNAL_SERVER_ERROR - otherwise

    @POST
    @Path("/saveAzureProjectInfo")
    public Response saveProjectInfo(ProjectData projectData) {

        try{
            createAllTables();
            insertOrganizationIfNotExists(projectData.organization());
        }catch(SQLException e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        if(invalidProjectValues(projectData)) return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Missing or potentially dangerous payload").build();

        String query;

        if(organizationPairExists(projectData)) query = "UPDATE projects SET alias = ?, organization = ? WHERE UUID = ?";
        else query = "INSERT INTO projects(alias, organization, UUID) VALUES (?,?,?)";

        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, projectData.azureAlias());
            statement.setString(2, projectData.organization());
            statement.setString(3, projectData.UUID());

            statement.executeUpdate();

            con.close();

        }catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity("Project info saved").build();
    }


    private static void insertOrganizationIfNotExists(String organization) throws SQLException {

        if(hasUnsafeCharacters(organization) || organizationExists(organization)) return;

        String query = "INSERT INTO organization(organization_name) VALUES (?)";

        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, organization);

            statement.executeUpdate();

            con.close();

        }catch (SQLException e ){
            throw new SQLException(e);
        }
    }

    // #---------------------------------------#
    // | Section to check for existing records |
    // #---------------------------------------#

    // Takes in object with PAT, username and organization
    // Checks if the combination of username and organization
    // has already assigned PAT.
    // Returns:
    //         - true if entry exists,
    //         - false otherwise.

    private static boolean accessTokenExists(AccessTokenObject accessTokenObject){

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

        }catch (SQLException e) {
            return false;
        }

        return exists;
    }

    // Takes in object with UUID, Azure alias and organization
    // Checks if the UUID has already assigned organization
    // and Azure Devops alias.
    // Returns:
    //         - true if entry exists,
    //         - false otherwise.

    private static boolean organizationPairExists(ProjectData projectData){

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

    private static boolean organizationExists(String organization){

        String query = "SELECT organization FROM organization WHERE organization_name = ?";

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

    public static int getWorkItemID(WorkItemObject workItemObject) {

        String projectUUID = workItemObject.projectUUID();
        String component = workItemObject.component();
        String vulnerability = workItemObject.vulnerability();

        try{
            createAllTables();
        }catch(SQLException e){ return -2;}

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

    public static String getAccessToken(String username, String organization) throws SQLException {
        try{
            createAllTables();
        }catch(SQLException e){ return null;}

        if(hasUnsafeCharacters(username)) return null;

        String query = "SELECT PAT FROM PAT WHERE username = ? AND organization = ? LIMIT 1";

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
    }

    // Takes in project UUID
    // Executes query that find organization and
    // project name in Azure devops that belongs
    // to specified UUID.
    // Returns:
    //         - ProjectOrganizationPair object if match was found
    //         - Empty ProjectOrganizationPair of no match was found

    @POST
    @Path("/getProjectInfo/{projectUUID}")
    public static ProjectOrganizationPair getProjectData(@PathParam("projectUUID") String projectUUID){

        String query = "SELECT organization, alias FROM PROJECTS WHERE UUID = ? LIMIT 1";
        if(hasUnsafeCharacters(projectUUID)) return new ProjectOrganizationPair("","");

        String organization;
        String projectName;
        try {
            Connection con = getConnection();
            PreparedStatement statement = con.prepareStatement(query);

            statement.setString(1, projectUUID);

            ResultSet rs = statement.executeQuery();

            rs.next();

            organization = rs.getString("organization");
            projectName = rs.getString("alias");

            rs.close();
            con.close();

        }catch (SQLException e) {
            return new ProjectOrganizationPair("","");
        }

        return new ProjectOrganizationPair(organization,projectName);
    }



    // #----------------------------#
    // | Section for database setup |
    // #----------------------------#

    // Returns connection to the database used for storing
    // information needed for storing PAT and project info.

    private static Connection getConnection() throws SQLException {
        String password = "dtrack";
        String username = "dtrack";
        String url = "jdbc:postgresql://postgres:5432/dt_postgres";

        return DriverManager.getConnection(url, username, password);
    }

    // Creates tables needed for storing and retrieving
    // PAT and project information

    private static void createAllTables() throws SQLException {
        if(tablesExists) return;

        createOrganizationTable();
        createAccessTokenTable();
        createProjectInfoTable();
        createWorkItemTable();

        tablesExists = true;
    }

    // Checks if specific table exists, if not
    // executes query that creates that table
    private static void createIfNotExists(String TABLE_EXISTS, String CREATE_TABLE) {

        try{
            Connection con = getConnection();

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(TABLE_EXISTS);

            rs.next();
            boolean exists = rs.getBoolean(1);
            rs.close();

            if(!exists) st.executeQuery(CREATE_TABLE);

            con.close();
        }catch (SQLException ignore){}
    }

    // Contains 2 queries:
    // 1. Query for Checking if organization table exists
    // 2. Query for creating organization table
    // -------------------------------------------------
    // Table name: ORGANIZATION
    // Column 1: organization_name   | VARCHAR(50)
    // PRIMARY KEY (organization_name)

    private static void createOrganizationTable() {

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
    // Column 1: PAT          | CHAR(52)
    // Column 2: username     | VARCHAR(50)
    // Column 3: organization | VARCHAR(50)
    // PRIMARY KEY (username,organization)
    // FOREIGN KEY(organization) REFERENCES ORGANIZATION(organization_name)
    
    private static void createAccessTokenTable() {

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
    // Column 2: alias        | VARCHAR(50)
    // Column 3: organization | VARCHAR(50)
    // PRIMARY KEY (UUID)
    // FOREIGN KEY(organization) REFERENCES ORGANIZATION(organization_name)

    private static void createProjectInfoTable() {

        if(tablesExists) return;

        String TABLE_EXISTS = "SELECT EXISTS (" +
                "   SELECT FROM information_schema.tables " +
                "   WHERE  table_schema = 'public'" +
                "   AND    table_name   = 'projects'" +
                "   );";

        String CREATE_TABLE = "CREATE TABLE PROJECTS("
                + "UUID CHAR(52) NOT NULL PRIMARY KEY,"
                + "alias VARCHAR(50) NOT NULL,"
                + "organization VARCHAR(50) NOT NULL," +
                "FOREIGN KEY(organization) REFERENCES ORGANIZATION(organization_name));";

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
    // PRIMARY KEY (vulnerability,component,project_UUID)
    // FOREIGN KEY(project_UUID) REFERENCES PROJECT(UUID)

    private static void createWorkItemTable() {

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
                + "project_UUID CHAR(52) NOT NULL," +
                "PRIMARY KEY(vulnerability,component,project_UUID)," +
                "FOREIGN KEY(project_UUID) REFERENCES PROJECTS(UUID));";

        createIfNotExists(TABLE_EXISTS, CREATE_TABLE);
    }


    // #------------------------#
    // | Section for validation |
    // #------------------------#
    
    // Checks whether the access token values carry any unsafe characters
    // that could lead to unexpected behavior or could allow SQL injection.
    // Returns: true if any part of input object contains invalid or
    // unsafe values otherwise false.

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

        String regex = "[,<>;/']";
        return Pattern.compile(regex).matcher(stringToVerify).find();
    }


}
