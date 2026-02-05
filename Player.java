import java.util.ArrayList;
import java.util.List;

public class Player {

    private final String name;
    private final List<Card> hand = new ArrayList<>();
    private int totalScore = 0;

    public Player(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public List<Card> getHand() { return hand; }
    public int getTotalScore() { return totalScore; }

    public void clearHand() { hand.clear(); }
    public void addCard(Card card) { hand.add(card); }
    public void addToTotalScore(int score) { totalScore += score; }

    public void resetTotalScore() { totalScore = 0; }

    public void showHand() {
        System.out.println(name + "'s hand:");
        for (int i = 0; i < hand.size(); i++) {
            System.out.println("  " + (i + 1) + ": " + hand.get(i));
        }
    }

    private int suitScore(String suit) {
        int total = 0;
        for (Card c : hand) {
            if (c.getSuit().equalsIgnoreCase(suit)) {
                total += c.getScoreValue();
            }
        }
        return total;
    }

    public String bestSuit() {
        String[] suits = {"Clubs", "Diamonds", "Hearts", "Spades"};
        String best = suits[0];
        int bestScore = suitScore(best);

        for (int i = 1; i < suits.length; i++) {
            int score = suitScore(suits[i]);
            if (score > bestScore) {
                bestScore = score;
                best = suits[i];
            }
        }
        return best;
    }

    public int bestSuitScore() {
        return suitScore(bestSuit());
    }
}
