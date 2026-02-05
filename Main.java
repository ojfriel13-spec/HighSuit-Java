import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final List<HighScoreEntry> highScores = new ArrayList<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Welcome to HighSuit");

        boolean playAgain = true;
        while (playAgain) {

            int players = askInt(sc, "Players (1 or 2): ", 1, 2);

            System.out.print("Player 1 name: ");
            String name1 = sc.nextLine().trim();
            if (name1.isEmpty()) name1 = "Player 1";
            Player p1 = new Player(name1);

            Player p2 = null;
            if (players == 2) {
                System.out.print("Player 2 name: ");
                String name2 = sc.nextLine().trim();
                if (name2.isEmpty()) name2 = "Player 2";
                p2 = new Player(name2);
            }

            int rounds = askInt(sc, "Number of rounds (1–3): ", 1, 3);

            // reset totals for this game
            p1.resetTotalScore();
            if (p2 != null) p2.resetTotalScore();

            // play the game (all rounds)
            for (int round = 1; round <= rounds; round++) {
                System.out.println("\n=== ROUND " + round + " ===");

                Deck deck = new Deck();
                deck.shuffle();

                playRound(sc, deck, p1);
                if (p2 != null) playRound(sc, deck, p2);
            }

            // show final totals
            System.out.println("\nGAME OVER");
            System.out.println(p1.getName() + " total: " + p1.getTotalScore());
            if (p2 != null) {
                System.out.println(p2.getName() + " total: " + p2.getTotalScore());
                if (p1.getTotalScore() > p2.getTotalScore()) {
                    System.out.println(p1.getName() + " WINS");
                } else if (p2.getTotalScore() > p1.getTotalScore()) {
                    System.out.println(p2.getName() + " WINS");
                } else {
                    System.out.println("It's a DRAW");
                }
            }

            // update high scores (average = total / rounds)
            updateHighScores(p1, rounds);
            if (p2 != null) updateHighScores(p2, rounds);

            // ask to view high score table
            System.out.print("\nView high score table? (Y/N): ");
            String view = sc.nextLine().trim();
            if (view.equalsIgnoreCase("Y")) {
                printHighScores();
            }

            // play another game?
            System.out.print("\nPlay another game? (Y/N): ");
            String again = sc.nextLine().trim();
            playAgain = again.equalsIgnoreCase("Y");
        }

        System.out.println("\nThanks for playing HighSuit!");
        sc.close();
    }

    private static void playRound(Scanner sc, Deck deck, Player p) {
        p.clearHand();
        for (int i = 0; i < 5; i++) {
            p.addCard(deck.dealCard());
        }

        System.out.println();
        System.out.println(p.getName() + "'s turn");
        p.showHand();
        System.out.println("Max possible suit score: " + p.bestSuitScore());

        boolean isComputer = p.getName().equalsIgnoreCase("Computer");

        String bonusSuit;
        if (isComputer) {
            bonusSuit = p.bestSuit();
            System.out.println("Computer chooses bonus suit: " + bonusSuit);
        } else {
            bonusSuit = askBonusSuit(sc, p);
        }

        if (isComputer) {
            autoSwap(p, deck);
        } else {
            manualSwap(sc, p, deck);
        }

        System.out.println("\nFinal hand for " + p.getName() + ":");
        p.showHand();

        String bestSuit = p.bestSuit();
        int score = p.bestSuitScore();
        if (bestSuit.equalsIgnoreCase(bonusSuit)) {
            score += 5;
        }

        p.addToTotalScore(score);

        System.out.println("Best suit: " + bestSuit);
        System.out.println("Round score: " + score);
    }

    private static int askInt(Scanner sc, String msg, int min, int max) {
        while (true) {
            System.out.print(msg);
            if (sc.hasNextInt()) {
                int v = sc.nextInt();
                sc.nextLine(); // clear newline
                if (v >= min && v <= max) {
                    return v;
                }
            } else {
                sc.nextLine(); // clear invalid
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }

    private static String askBonusSuit(Scanner sc, Player player) {
        while (true) {
            System.out.print("Choose bonus suit (Clubs/Diamonds/Hearts/Spades): ");
            String suit = sc.nextLine().trim();
            if (suit.equalsIgnoreCase("Clubs") ||
                    suit.equalsIgnoreCase("Diamonds") ||
                    suit.equalsIgnoreCase("Hearts") ||
                    suit.equalsIgnoreCase("Spades")) {
                return suit;
            }
            System.out.println("Invalid suit name.");
        }
    }

    private static void manualSwap(Scanner sc, Player player, Deck deck) {
        int swaps = askInt(sc, player.getName() + ", how many cards to swap (0–4)? ", 0, 4);
        for (int i = 0; i < swaps; i++) {
            int index = askInt(sc, "Enter card number to swap (1–" + player.getHand().size() + "): ",
                    1, player.getHand().size()) - 1;
            player.getHand().set(index, deck.dealCard());
        }
    }

    private static void autoSwap(Player player, Deck deck) {
        String targetSuit = player.bestSuit();
        int swaps = 0;
        for (int i = 0; i < player.getHand().size() && swaps < 4; i++) {
            Card c = player.getHand().get(i);
            if (!c.getSuit().equalsIgnoreCase(targetSuit)) {
                player.getHand().set(i, deck.dealCard());
                swaps++;
            }
        }
        System.out.println("Computer swapped " + swaps + " card(s).");
    }

    private static void updateHighScores(Player p, int rounds) {
        int average = p.getTotalScore() / rounds;
        highScores.add(new HighScoreEntry(p.getName(), average));
        highScores.sort(Comparator.comparingInt(HighScoreEntry::getAverageScore).reversed());
        if (highScores.size() > 5) {
            highScores.remove(highScores.size() - 1);
        }
    }

    private static void printHighScores() {
        if (highScores.isEmpty()) {
            System.out.println("\nNo high scores yet.");
            return;
        }
        System.out.println("\nHIGH SCORES (average per round):");
        int rank = 1;
        for (HighScoreEntry entry : highScores) {
            System.out.println(rank + ". " + entry.getName() + " - " + entry.getAverageScore());
            rank++;
        }
    }
}
