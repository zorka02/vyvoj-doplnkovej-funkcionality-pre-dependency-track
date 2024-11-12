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
    @Path("/getPAT")
    @AuthenticationNotRequired
    public static Response getPatTest()   {
        String query = "SELECT PAT FROM PAT LIMIT 1";
        String pat;

        try {
            Connection con = getConnection();

            Statement st = con.createStatement();
            ResultSet count = st.executeQuery(query);

            count.next();

            pat = count.getString("PAT");

            count.close();
            con.close();

        }catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }

        return Response.status(Response.Status.OK).entity(pat).build();
    }

    @POST
    @Path("/savePAT")
    @AuthenticationNotRequired
    public Response savePAT() throws SQLException {
        String query = "INSERT INTO PAT (PAT) VALUES (?)";

        return Response.status(Response.Status.NOT_IMPLEMENTED).entity("Not yet implemented").build();
    }

    private static Connection getConnection() throws SQLException {
        String password = "dtrack";
        String username = "dtrack";
        String url = "jdbc:postgresql://localhost:5432/dt_postgres";

        return DriverManager.getConnection(url, username, password);
    }

}
