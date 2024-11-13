package org.dependencytrack.resources.custom.resources;

import alpine.server.auth.AuthenticationNotRequired;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;


import java.sql.*;

/**
 * JAX-RS resources for database connectivity operations.
 *
 * @author Juraj Molčan
 */
@Path("/custom/postgres")
public class DatabaseResource {

    private static boolean tableExists = false;

    public static String getPAT() throws SQLException {
        try{
            createTable();
        }catch(SQLException e){
            return "";
        }

        String query = "SELECT PAT FROM PAT LIMIT 1";

        Connection con = getConnection();

        Statement st = con.createStatement();
        ResultSet count = st.executeQuery(query);

        count.next();

        String pat = count.getString("PAT");

        count.close();
        con.close();

        return pat;
    }

    @POST
    @Path("/getPAT")
    @AuthenticationNotRequired
    public static Response getPatTest(){
        try{
            createTable();
        }catch(SQLException e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        String query = "SELECT PAT FROM PAT LIMIT 1";
        String pat;

        try {
            Connection con = getConnection();

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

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
    public Response savePAT() {
        try{
            createTable();
        }catch(SQLException e){
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }



        String query = "INSERT INTO PAT (PAT) VALUES (?)";

        return Response.status(Response.Status.NOT_IMPLEMENTED).entity("Not yet implemented").build();
    }

    private static Connection getConnection() throws SQLException {
        String password = "dtrack";
        String username = "dtrack";
        String url = "jdbc:postgresql://postgres:5432/dt_postgres";

        return DriverManager.getConnection(url, username, password);
    }


    private static void createTable() throws SQLException {

        if(tableExists) return;

        String TABLE_EXISTS = "SELECT EXISTS (" +
                "   SELECT FROM information_schema.tables " +
                "   WHERE  table_schema = 'public'" +
                "   AND    table_name   = 'pat'" +
                "   );";
        String CREATE_TABLE = "CREATE TABLE PAT("
                + "PAT CHAR(52) PRIMARY KEY NOT NULL,"
                + "name VARCHAR(50) NOT NULL,"
                + "surname VARCHAR(50) NOT NULL)";


        Connection con = getConnection();

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(TABLE_EXISTS);

        rs.next();
        boolean exists = rs.getBoolean(1);
        rs.close();

        if(!exists) st.executeQuery(CREATE_TABLE);

        con.close();
        tableExists = true;
    }


}
