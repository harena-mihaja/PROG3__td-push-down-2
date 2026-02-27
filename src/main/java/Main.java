import java.util.List;

public class Main {
    public static void main(String[] args) {
        DataRetriever dataRetriever = new DataRetriever();

        System.out.println("=== Q1 - Nombre total de votes ===");
        long totalVotes = dataRetriever.countAllVotes();
        System.out.println("totalVotes=" + totalVotes);

        System.out.println("=== Q2 - Nombre de votes par type ===");
        List<VoteTypeCount> voteTypeCountList = dataRetriever.countVotesByType();
        System.out.println(voteTypeCountList);

        System.out.println("=== Q3 - Nombre de votes valides par candidat ===");
        List<CandidateVoteCount> candidateVoteCounts = dataRetriever.countValidVotesByCandidate();
        System.out.println(candidateVoteCounts);

        System.out.println("=== Q4 - Synthèse globale des votes (une seule ligne) === ");
        VoteSummary voteSummary = dataRetriever.computeVoteSummary();
        System.out.println(voteSummary);

        System.out.println("=== Q5 - Taux de participation ===");
        double participationRate = dataRetriever.computeTurnoutRate();
        System.out.println(participationRate);

        System.out.println("=== Q6 - Résultat élection ===");
        ElectionResult winner = dataRetriever.findWinner();
        System.out.println(winner);
    }
}
