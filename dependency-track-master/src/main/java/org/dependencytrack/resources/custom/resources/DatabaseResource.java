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


    public static String getPAT() throws SQLException {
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
    @Path("/savePAT")
    @AuthenticationNotRequired
    public Response savePAT() throws SQLException {
        String query = "INSERT INTO PAT (PAT) VALUES (?)";
        /*
        Connection con = getConnection();

        Statement st = con.createStatement();
        ResultSet count = st.executeQuery(query);

        count.next();

        String pat = count.getString("PAT");

        count.close();
        con.close();
        */

        return Response.status(Response.Status.OK).entity("Not yet implemented").build();
    }

    private static Connection getConnection() throws SQLException {
        // # Removed password and username before pushing
        String password = "";
        String username = "";
        String url = "jdbc:postgresql://localhost:5432/dt_postgres";

        return DriverManager.getConnection(url, username, password);
    }

}
