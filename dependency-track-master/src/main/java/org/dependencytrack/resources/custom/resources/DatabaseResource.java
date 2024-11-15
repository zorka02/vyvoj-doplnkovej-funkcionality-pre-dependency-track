package org.dependencytrack.resources.custom.resources;

import alpine.server.auth.AuthenticationNotRequired;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import org.dependencytrack.resources.custom.dataObjects.Data;
import org.dependencytrack.resources.custom.dataObjects.PATObject;
import org.dependencytrack.resources.custom.dataObjects.ProjectOrganizationPair;


import java.sql.*;
import java.util.regex.Pattern;

/**
 * JAX-RS resources for database connectivity operations.
 *
 * @author Juraj Molčan
 */
@Path("/custom/postgres")
public class DatabaseResource {

    //TODO: Before full release update the No authentication needed

    private static boolean tableExists = false;

    public static String getPAT(String username) throws SQLException {
        try{
            createAllTables();
        }catch(SQLException e){ return "";}

        if(hasUnsafeCharacters(username)) return "";

        String query = "SELECT PAT FROM PAT WHERE username = ? LIMIT 1";

        Connection con = getConnection();
        PreparedStatement statement = con.prepareStatement(query);

        statement.setString(1, username);

        ResultSet rs = statement.executeQuery();

        rs.next();

        String pat = rs.getString("PAT");

        rs.close();
        con.close();

        return pat;
    }

    // TODO: Remove before full release, intended for testing only
    @POST
    @Path("/getPAT/{username}")
    @AuthenticationNotRequired
    public static Response getPatTest(@PathParam("username") String username){

        try{
            createAllTables();
        }catch(SQLException e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        if(hasUnsafeCharacters(username)) return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Missing or potentially dangerous payload").build();

        String query = "SELECT PAT FROM PAT WHERE username = ? LIMIT 1";

        String pat;
        try {
            Connection con = getConnection();
            PreparedStatement statement = con.prepareStatement(query);

            statement.setString(1, username);

            ResultSet rs = statement.executeQuery();

            rs.next();

            pat = rs.getString("PAT");

            rs.close();
            con.close();

        }catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity(pat).build();
    }

    @POST
    @Path("/savePAT")
    @AuthenticationNotRequired
    public Response savePAT(PATObject patObject) {

        try{
            createAllTables();
        }catch(SQLException e){
            return Response.status(Response.Status.EXPECTATION_FAILED).entity(e.getMessage()).build();
        }

        if(invalidValues(patObject)) return Response.status(Response.Status.FORBIDDEN).entity("Missing or potentially dangerous payload").build();

        String query;

        if(patExists(patObject)) query = "UPDATE PAT SET PAT = ? WHERE username = ? AND organization = ?";
        else query = "INSERT INTO PAT(pat,username,organization) VALUES (?,?,?)";

        int rows;
        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, patObject.pat());
            statement.setString(2, patObject.username());
            statement.setString(3, patObject.organization());

            rows = statement.executeUpdate();

            con.close();

        }catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        if(rows == 1) return Response.status(Response.Status.OK).entity("Pat saved").build();
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error while saving PAT, number of rows modified: " + rows).build();
    }

    private static boolean patExists(PATObject patObject){

        String query = "SELECT COUNT(*) FROM PAT WHERE username = ? AND organization = ?";

        boolean exists;
        try {
            Connection con = getConnection();

            PreparedStatement statement = con.prepareStatement(query);
            statement.setString(1, patObject.username());
            statement.setString(2, patObject.organization());

            ResultSet rs = statement.executeQuery();
            exists = rs.next();

            con.close();

        }catch (SQLException e) {
            return false;
        }

        return exists;
    }

    static Data getDataObject(String username, String projectUUID) throws SQLException {

        ProjectOrganizationPair projectInfo = getProjectInfo(projectUUID);

        return new Data(getPAT(username),projectInfo.project(),projectInfo.organization());
    }


    private static ProjectOrganizationPair getProjectInfo(String projectUUID){

        String query = "SELECT organization, alias FROM projects WHERE uuid = ? LIMIT 1";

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


    private static Connection getConnection() throws SQLException {
        String password = "dtrack";
        String username = "dtrack";
        String url = "jdbc:postgresql://postgres:5432/dt_postgres";

        return DriverManager.getConnection(url, username, password);
    }

    private static void createAllTables() throws SQLException {
        if(tableExists) return;

        createPATTable();
        createProjectInfoTable();

        tableExists = true;
    }

    private static void createPATTable() throws SQLException {

        if(tableExists) return;

        String TABLE_EXISTS = "SELECT EXISTS (" +
                "   SELECT FROM information_schema.tables " +
                "   WHERE  table_schema = 'public'" +
                "   AND    table_name   = 'pat'" +
                "   );";

        String CREATE_TABLE = "CREATE TABLE PAT("
                + "PAT CHAR(52) NOT NULL,"
                + "username VARCHAR(50) NOT NULL,"
                + "organization VARCHAR(50) NOT NULL," +
                "PRIMARY KEY (username,organization));";

        createIfNotExists(TABLE_EXISTS, CREATE_TABLE);
    }


    private static void createProjectInfoTable() throws SQLException {

        if(tableExists) return;

        String TABLE_EXISTS = "SELECT EXISTS (" +
                "   SELECT FROM information_schema.tables " +
                "   WHERE  table_schema = 'public'" +
                "   AND    table_name   = 'projects'" +
                "   );";

        String CREATE_TABLE = "CREATE TABLE PROJECTS("
                + "UUID CHAR(52) NOT NULL PRIMARY KEY,"
                + "alias VARCHAR(50) NOT NULL,"
                + "organization VARCHAR(50) NOT NULL);";


        createIfNotExists(TABLE_EXISTS, CREATE_TABLE);
    }

    private static void createIfNotExists(String TABLE_EXISTS, String CREATE_TABLE) throws SQLException {
        Connection con = getConnection();

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(TABLE_EXISTS);

        rs.next();
        boolean exists = rs.getBoolean(1);
        rs.close();

        if(!exists) st.executeQuery(CREATE_TABLE);

        con.close();
    }

    private static boolean invalidValues(PATObject patObject) {
        if(hasUnsafeCharacters(patObject.pat())) return true;
        else if(hasUnsafeCharacters(patObject.username())) return true;
        else return hasUnsafeCharacters(patObject.organization());
    }

    private static boolean hasUnsafeCharacters(String stringToVerify){
        if(stringToVerify == null || stringToVerify.isEmpty()) return false;

        String regex = "[,<>;/'-]";
        return Pattern.compile(regex).matcher(stringToVerify).find();
    }


}
