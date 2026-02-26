import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

    public List<VoteTypeCount> countVotesByType()
    {
        String sql;
        List<VoteTypeCount> voteTypeCountList;

        voteTypeCountList = new ArrayList<>();
        sql =
                """
                SELECT vote.vote_type, count(vote.voter_id) as count FROM vote GROUP BY vote.vote_type ORDER BY vote_type
                """;
        try (Connection connection = dbConnection.getConnection()) {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
            {
                VoteTypeCount voteTypeCount = new VoteTypeCount();
                voteTypeCount.setCount(rs.getInt("count"));
                voteTypeCount.setVoteType(VoteType.valueOf(rs.getString("vote_type")));
                voteTypeCountList.add(voteTypeCount);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return (voteTypeCountList);
    }
    public List<CandidateVoteCount> countValidVotesByCandidate()
    {
        String sql;
        List<CandidateVoteCount> candidateVoteCounts;

        sql =
                """
                SELECT c.name, COUNT(CASE v.vote_type WHEN 'VALID' THEN 1 ELSE NULL END) from vote v JOIN candidate c on c.id = v.candidate_id GROUP BY c.name;
                """;
        candidateVoteCounts = new ArrayList<>();
        try (Connection connection = dbConnection.getConnection()) {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
            {
                CandidateVoteCount candidateVoteCount = new CandidateVoteCount();
                candidateVoteCount.setCandidateName(rs.getString("name"));
                candidateVoteCount.setValidVoteCount(rs.getInt("count"));
                candidateVoteCounts.add(candidateVoteCount);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return  (candidateVoteCounts);
    }
}
