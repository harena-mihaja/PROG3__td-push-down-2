public class CandidateVoteCount {
    private String candidateName;
    private int validVoteCount;

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public int getValidVoteCount() {
        return validVoteCount;
    }

    public void setValidVoteCount(int validVoteCount) {
        this.validVoteCount = validVoteCount;
    }

    @Override
    public String toString() {
       return (candidateName + "=" + validVoteCount);
    }
}
