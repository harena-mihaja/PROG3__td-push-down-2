import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DataRetriever {
    private final DBConnection dbConnection = new DBConnection();

    public long countAllVotes()
    {
        String sql;

        sql =
                """
                SELECT COUNT(voter_id) as total_votes FROM vote;
                """;

        try(Connection connection = dbConnection.getConnection()) {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return (rs.getLong("total_votes"));
            rs.close();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return (0);
    }
}
