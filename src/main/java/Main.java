public class Main {
    public static void main(String[] args) {
        DataRetriever dataRetriever = new DataRetriever();

        System.out.println("=== Q1 - Nombre total de votes ===");
        long totalVotes = dataRetriever.countAllVotes();
        System.out.println("totalVotes=" + totalVotes);
    }
}
