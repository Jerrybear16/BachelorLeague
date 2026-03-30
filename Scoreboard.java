import java.util.ArrayList;

public class Scoreboard {
    private static final int SCORE_ONE_ON_ONE          =  25;
    private static final int SCORE_NO_ROSE_ONE_ON_ONE  = -35;
    private static final int SCORE_NOT_RIGHT_REASONS   =  10;
    private static final int SCORE_CRIES               =   5;
    private static final int SCORE_IN_LOVE             =  10;
    private static final int SCORE_LAST_ROSE           =  15;
    private static final int SCORE_GROUP_DATE_ROSE     =  15;
    private static final int SCORE_GROUP_DATE_WIN      =   5;
    private static final int SCORE_TWO_ON_ONE          =  30;
    private static final int SCORE_FIRST_IMPRESSION    = 100;
    private static final int SCORE_STEALS_BACHELOR     =   5;
    private static final int SCORE_KISS                =   5;
    private static final int SCORE_ROSE_RECEIVED       =   5;
    private static final int SCORE_GROUP_DATE          =   5;
    private static final int SCORE_DATE_CARD           =   5;

    private ArrayList<Player> players;
    private int kisses;

    public Scoreboard(ArrayList<Player> players) {
        this.players = players;
        kisses = 0;
    }

    public int getKisses() {
        return kisses;
    }

    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("--- Scoreboard ---\n\t");
        for (int i = 0; i < players.size(); i++) {
            builder.append((i + 1) + ". " + players.get(i).getName() + " - " + players.get(i).getScore());
            if (i < players.size() - 1) { builder.append("\n\t"); }
        }
        return builder.toString();
    }

    public int getScore(int scoringPlay) {
        int score = 0;
        if      (scoringPlay == 1)  { score = SCORE_ONE_ON_ONE; }
        else if (scoringPlay == 2)  { score = SCORE_NO_ROSE_ONE_ON_ONE; }
        else if (scoringPlay == 3)  { score = SCORE_NOT_RIGHT_REASONS; }
        else if (scoringPlay == 4)  { score = SCORE_CRIES; }
        else if (scoringPlay == 5)  { score = SCORE_IN_LOVE; }
        else if (scoringPlay == 6)  { score = SCORE_LAST_ROSE; }
        else if (scoringPlay == 7)  { score = SCORE_GROUP_DATE_ROSE; }
        else if (scoringPlay == 8)  { score = SCORE_GROUP_DATE_WIN; }
        else if (scoringPlay == 9)  { score = SCORE_TWO_ON_ONE; }
        else if (scoringPlay == 10) { score = SCORE_FIRST_IMPRESSION; }
        else if (scoringPlay == 11) { score = SCORE_STEALS_BACHELOR; }
        else if (scoringPlay == 12) { score = SCORE_KISS; kisses++; }
        else if (scoringPlay == 13) { score = SCORE_ROSE_RECEIVED; }
        else if (scoringPlay == 14) { score = SCORE_GROUP_DATE; }
        else if (scoringPlay == 15) { score = SCORE_DATE_CARD; }
        return score;
    }
}
