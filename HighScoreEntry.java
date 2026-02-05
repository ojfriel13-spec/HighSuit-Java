public class HighScoreEntry {
    private final String name;
    private final int averageScore;

    public HighScoreEntry(String name, int averageScore) {
        this.name = name;
        this.averageScore = averageScore;
    }

    public String getName() {
        return name;
    }

    public int getAverageScore() {
        return averageScore;
    }
}
