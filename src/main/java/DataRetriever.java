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
                SELECT c.name, COUNT(CASE v.vote_type WHEN 'VALID' THEN 1  END) from vote v JOIN candidate c on c.id = v.candidate_id GROUP BY c.name;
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
    public VoteSummary computeVoteSummary()
    {
        String sql;
        VoteSummary result;

        sql =
                """
                        SELECT COUNT(CASE vote_type
                        WHEN 'VALID' THEN 1 END) as valid_count,
                        COUNT(CASE vote_type
                        WHEN 'BLANK' THEN 1 END) as blank_count,
                        COUNT(CASE vote_type
                        WHEN 'NULL' THEN 1 END) as null_count
                        from vote;
                """;
        result = null;
        try(Connection connection = dbConnection.getConnection()) {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
            {
                result = new VoteSummary();
                result.setValidCount(rs.getInt("valid_count"));
                result.setBlankCount(rs.getInt("blank_count"));
                result.setNullCount(rs.getInt("null_count"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return (result);
    }

    public double computeTurnoutRate()
    {
        String sql;
        double result;

        result = 0;
        sql =
                """
                select (total_votes::numeric / total_votes::numeric) * 100 as turnout_rate
                from (select count(id) as total_votes from vote),
                (select count(id) as total_voters from voter);
                """;
        try(Connection connection = dbConnection.getConnection()) {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                result = rs.getDouble("turnout_rate");
            rs.close();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return (result);
    }

    public ElectionResult findWinner()
    {
        ElectionResult winner;
        String sql;

        winner = null;
        sql =
                """
                        SELECT c.name as candidate_name, COUNT(
                        CASE vote_type
                        WHEN 'VALID' THEN 1 END) AS valid_votes
                        FROM vote v
                        JOIN candidate c
                        ON c.id = v.candidate_id
                        GROUP BY c.name ORDER BY valid_votes DESC LIMIT 1;
                """;
        try (Connection connection = dbConnection.getConnection()) {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
            {
                winner = new ElectionResult();
                winner.setCandidateName(rs.getString("candidate_name"));
                winner.setValidVoteCount(rs.getInt("valid_votes"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return (winner);
    }
}
