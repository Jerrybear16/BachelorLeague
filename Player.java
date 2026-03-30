import java.util.*;

public class Player {
    private int id;
    private String name;
    private int score;
    private int kisses;
    private HashMap<Integer, Contestant> finalFour;
    private HashMap<Integer, Contestant> wildcards;
    private Contestant winner;
    private boolean weeklyBonus;

    public Player(String name, int id, int score) {
        this.id = id;
        this.score = score;
        this.name = name;
        finalFour = new HashMap<>();
        wildcards = new HashMap<>();
        winner = null;
        kisses = 0;
    }

    public void addFF(Contestant contestant) {
        if (finalFour.size() < 4) {
            finalFour.put(contestant.getID(), contestant);
        }
    }

    public Contestant findFF(Contestant contestant) {
        return finalFour.get(contestant.getID());
    }

    public HashMap<Integer, Contestant> getFF() {
        return finalFour;
    }

    public void addWC(Contestant contestant) {
        if (wildcards.size() < 2) {
            wildcards.put(contestant.getID(), contestant);
        }
    }

    public void clearWC() {
        wildcards = new HashMap<>();
    }

    public Contestant findWC(Contestant contestant) {
        return wildcards.get(contestant.getID());
    }

    public HashMap<Integer, Contestant> getWC() {
        return wildcards;
    }

    public int getID() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int points) {
        score = score + points;
    }

    public Contestant getWinner() {
        return winner;
    }

    public boolean isWinner(Contestant contestant) {
        if (winner == null) { return false; }
        return contestant.getID() == winner.getID();
    }

    public void setWinner(Contestant contestant) {
        if (finalFour.containsValue(contestant)) {
            winner = contestant;
        }
    }

    public void setWeeklyBonus(boolean over) {
        weeklyBonus = over;
    }

    public boolean getWeeklyBonus() {
        return weeklyBonus;
    }

    public int getKisses() {
        return kisses;
    }

    public void setKisses(int count) {
        kisses = count;
    }

    public String toString() {
        StringBuilder builder = new StringBuilder();

        builder.append("Player: " + name + ", Score: " + score);
        builder.append(weeklyBonus ? " Bonus: over/yes" : " Bonus: under/no");
        builder.append(" Kisses: " + kisses + "\n");

        if (winner != null) {
            builder.append("\t\t\tWinner: " + winner.getName() + "\n");
        }

        if (!finalFour.isEmpty()) {
            builder.append("\t\t\tFinal Four:\n\t\t\t");
            for (Contestant contestant : finalFour.values()) {
                builder.append(contestant.toString() + "\t\t\t");
            }
        }

        if (!wildcards.isEmpty()) {
            builder.append("\t\t\tWildcards:\n\t\t\t");
            for (Contestant contestant : wildcards.values()) {
                builder.append(contestant.toString() + "\t\t\t");
            }
        }

        return builder.toString();
    }
}
