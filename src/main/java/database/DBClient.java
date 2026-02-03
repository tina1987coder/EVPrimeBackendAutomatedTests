package database;

import models.request.PostUpdateEventRequest;
import util.Configuration;

import java.sql.*;

public class DBClient {

    Connection conn;

    private void connect() throws SQLException {
        System.out.println("DB URL = " + Configuration.DB_URL);
        conn = DriverManager.getConnection(Configuration.DB_URL, Configuration.DB_USER, Configuration.DB_PASS);
    }

    public PostUpdateEventRequest getEventFromDB(String id) throws SQLException {
        connect();

        String sql = "SELECT * FROM public.\"Events\" WHERE id='" + id + "'";
        System.out.println("SQL = " + sql);

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        if (!rs.next()) {
            conn.close();
            return null;
        }

        PostUpdateEventRequest event = PostUpdateEventRequest.builder()
                .title(rs.getString("title"))
                .image(rs.getString("image"))
                .date(rs.getString("date"))
                .location(rs.getString("location"))
                .description(rs.getString("description"))
                .build();

        conn.close();
        return event;
    }

    public boolean isEventDeleted(String id) throws SQLException {
        connect();

        String sql = "DELETE FROM public.\"Events\" WHERE id='" + id + "'";
        System.out.println("SQL = " + sql);

        PreparedStatement pstmt = conn.prepareStatement(sql);
        boolean deleted = pstmt.executeUpdate() == 1;

        conn.close();
        return deleted;
    }
}
