import java.io.*;
import java.util.*;

public class FantasyBachelor {

    private static void say(String message) {
        System.out.println("\t" + message);
    }

    private static Player makePlayer(String[] parts, HashMap<Integer, Contestant> contestants) {
        String playerName = parts[0];
        int playerId = Integer.parseInt(parts[1]);
        int playerScore = Integer.parseInt(parts[2]);

        Player newPlayer = new Player(playerName, playerId, playerScore);

        if (parts.length >= 4) { addFinalFours(newPlayer, contestants, parts[3]); }
        if (parts.length >= 5) { addWildcards(newPlayer, contestants, parts[4]); }
        if (parts.length >= 6) { newPlayer.setWeeklyBonus(Integer.parseInt(parts[5]) == 1); }
        if (parts.length >= 7) { newPlayer.setKisses(Integer.parseInt(parts[6])); }

        return newPlayer;
    }

    private static void addFinalFours(Player player, HashMap<Integer, Contestant> contestants, String idList) {
        if (idList.length() < 1) { return; }
        String[] idStrings = idList.split(";");
        for (int i = 0; i < idStrings.length - 1; i++) {
            player.addFF(contestants.get(Integer.parseInt(idStrings[i])));
        }
        player.setWinner(contestants.get(Integer.parseInt(idStrings[idStrings.length - 1])));
    }

    private static void addWildcards(Player player, HashMap<Integer, Contestant> contestants, String idList) {
        if (idList.length() < 1) { return; }
        for (String id : idList.split(";")) {
            player.addWC(contestants.get(Integer.parseInt(id)));
        }
    }

    private static void readPlayers(ArrayList<Player> players, Scanner scanner, HashMap<Integer, Contestant> contestants) {
        String[] parts = scanner.nextLine().split(",");
        players.add(makePlayer(parts, contestants));
    }

    private static void sortByScore(ArrayList<Player> players) {
        mergeSort(players, players.size());
    }

    private static void mergeSort(ArrayList<Player> players, int size) {
        if (size < 2) { return; }
        int mid = size / 2;
        ArrayList<Player> left = new ArrayList<>();
        ArrayList<Player> right = new ArrayList<>();

        for (int i = 0; i < mid; i++) { left.add(players.get(i)); }
        for (int i = mid; i < size; i++) { right.add(players.get(i)); }

        mergeSort(left, mid);
        mergeSort(right, size - mid);
        merge(players, left, right, mid, size - mid);
    }

    private static void merge(ArrayList<Player> players, ArrayList<Player> left, ArrayList<Player> right, int leftSize, int rightSize) {
        int i = 0, j = 0, k = 0;
        while (i < leftSize && j < rightSize) {
            if (left.get(i).getScore() >= right.get(j).getScore()) {
                players.set(k++, left.get(i++));
            } else {
                players.set(k++, right.get(j++));
            }
        }
        while (i < leftSize) { players.set(k++, left.get(i++)); }
        while (j < rightSize) { players.set(k++, right.get(j++)); }
    }

    private static PrintWriter openTempFile(File tempFile) {
        try {
            tempFile.createNewFile();
        } catch (IOException e) {
            say("Something went wrong creating temp file");
            System.exit(0);
        }
        try {
            return new PrintWriter(tempFile);
        } catch (FileNotFoundException e) {
            say("Temp file not found after creation");
            System.exit(0);
        }
        return null;
    }

    private static void closeTempFile(PrintWriter writer, File tempFile, File targetFile) {
        tempFile.renameTo(targetFile);
        writer.close();
        tempFile.delete();
    }

    private static void saveContestants(File targetFile, HashMap<Integer, Contestant> contestants) {
        File tempFile = new File("ContestantTemp.txt");
        PrintWriter writer = openTempFile(tempFile);
        writeContestants(writer, contestants);
        closeTempFile(writer, tempFile, targetFile);
    }

    private static void savePlayers(File targetFile, ArrayList<Player> players) {
        File tempFile = new File("PlayerTemp.txt");
        PrintWriter writer = openTempFile(tempFile);
        writePlayers(writer, players);
        closeTempFile(writer, tempFile, targetFile);
    }

    private static void writePlayers(PrintWriter writer, ArrayList<Player> players) {
        for (Player player : players) {
            StringBuilder builder = new StringBuilder();
            builder.append(player.getName() + ",");
            builder.append(player.getID() + ",");
            builder.append(player.getScore() + ",");

            for (Contestant contestant : player.getFF().values()) {
                builder.append(contestant.getID() + ";");
            }
            if (player.getWinner() != null) {
                builder.append(player.getWinner().getID());
            }
            builder.append(",");

            for (Contestant contestant : player.getWC().values()) {
                builder.append(contestant.getID() + ";");
            }

            builder.append("," + (player.getWeeklyBonus() ? 1 : 0));
            builder.append("," + player.getKisses());

            writer.println(builder.toString());
            writer.flush();
        }
    }

    private static void writeContestants(PrintWriter writer, HashMap<Integer, Contestant> contestants) {
        for (Contestant contestant : contestants.values()) {
            StringBuilder builder = new StringBuilder();
            builder.append(contestant.getName() + ",");
            builder.append(contestant.getID() + ",");
            builder.append(contestant.activeString());
            writer.println(builder.toString());
            writer.flush();
        }
    }

    private static void readContestants(HashMap<Integer, Contestant> contestants, Scanner scanner) {
        String[] parts = scanner.nextLine().split(",");
        Contestant contestant = makeContestant(parts);
        contestants.put(contestant.getID(), contestant);
    }

    private static Contestant makeContestant(String[] parts) {
        String name = parts[0];
        int id = Integer.parseInt(parts[1]);
        boolean active = Integer.parseInt(parts[2]) == 1;
        return new Contestant(name, id, active);
    }

    private static void loadContestants(HashMap<Integer, Contestant> contestants, File contestantFile) {
        Scanner scanner = null;
        try {
            scanner = new Scanner(contestantFile);
        } catch (FileNotFoundException e) {
            say("Contestant file not found");
            System.exit(0);
        }
        while (scanner.hasNext()) {
            readContestants(contestants, scanner);
        }
        scanner.close();
    }

    private static void loadPlayers(ArrayList<Player> players, File playerFile, HashMap<Integer, Contestant> contestants) {
        Scanner scanner = null;
        try {
            scanner = new Scanner(playerFile);
        } catch (FileNotFoundException e) {
            say("Player file not found");
            System.exit(0);
        }
        while (scanner.hasNext()) {
            readPlayers(players, scanner, contestants);
        }
        scanner.close();
    }

    private static void printMainMenu() {
        say("Enter the action you want to take:");
        say("\t1. Enter player contestant selections (final fours)");
        say("\t2. Make weekly selections");
        say("\t3. Enter player winner selection");
        say("\t4. Enter a score");
        say("\t5. Report group date");
        say("\t6. Report rose ceremony");
        say("\t7. Weekly bonus over/yes hits");
        say("\t8. Weekly bonus under/no hits");
        say("\t9. Eliminate a contestant");
        say("\t10. Display all players");
        say("\t11. Display all contestants");
        say("\t12. Check for kisses");
        say("\t13. Exit");
    }

    private static void printScoringMenu() {
        say("Enter the scoring play:");
        say("\t1. One-on-one date");
        say("\t2. One-on-one date, but did not receive rose");
        say("\t3. 'Not here for the right reasons'");
        say("\t4. Cries");
        say("\t5. Tells the Bachelor she's in love or falling in love with him");
        say("\t6. Girl gets last rose of the rose ceremony");
        say("\t7. Receives a group date rose");
        say("\t8. Winning team of group date");
        say("\t9. On 2-on-1 date");
        say("\t10. First impression rose");
        say("\t11. Tries to steal the Bachelor from another girl");
        say("\t12. Kissed the Bachelor");
        say("\t13. Rose received");
        say("\t14. Goes on group date");
        say("\t15. Reads date card");
    }

    private static void printPlayerMenu(ArrayList<Player> players) {
        say("Select a player:");
        for (int i = 0; i < players.size(); i++) {
            say((i + 1) + ". " + players.get(i).toString());
        }
    }

    private static void printContestantMenu(HashMap<Integer, Contestant> contestants) {
        say("Select a contestant:");
        for (Contestant contestant : contestants.values()) {
            if (contestant.isActive()) {
                say(contestant.getID() + ". " + contestant.toString());
            }
        }
    }

    private static void updatePlayers(Contestant contestant, ArrayList<Player> players, int score, int scoringPlay) {
        for (Player player : players) {
            if (player.getWinner() != null && player.isWinner(contestant)) {
                say(player.getName() + " selected " + contestant.getName() + " as the winner. Adding bonus");
                if (scoringPlay == 1 || scoringPlay == 7) {
                    score += 10;
                } else if (scoringPlay == 2) {
                    score -= 10;
                } else if (scoringPlay == 3 || scoringPlay == 4 || scoringPlay == 5 || scoringPlay == 6
                        || scoringPlay == 11 || scoringPlay == 12 || scoringPlay == 13 || scoringPlay == 14) {
                    score += 5;
                }
            }
            if (player.getFF().containsValue(contestant)) {
                say(player.getName() + " has " + contestant.getName() + " in final 4");
                player.setScore(score);
                say(player.getName() + " score is now " + player.getScore());
            }
            if (player.getWC().containsValue(contestant)) {
                say(player.getName() + " has " + contestant.getName() + " this week");
                player.setScore(score);
                say(player.getName() + " score is now " + player.getScore());
            }
        }
    }

    private static Player getPlayer(Scanner scanner, ArrayList<Player> players) {
        int selection;
        while (true) {
            selection = getInput(scanner);
            if (selection > 0 && selection <= players.size()) { break; }
            say("Invalid entry, try again");
        }
        return players.get(selection - 1);
    }

    private static Contestant getContestant(Scanner scanner, HashMap<Integer, Contestant> contestants) {
        int selection;
        while (true) {
            selection = getInput(scanner);
            if (contestants.containsKey(selection)) { break; }
            say("Invalid entry. Enter a number shown in the list.");
        }
        return contestants.get(selection);
    }

    private static int getScoringPlay(Scanner scanner) {
        int selection;
        while (true) {
            selection = getInput(scanner);
            if (selection > 0 && selection <= 15) { break; }
            say("Invalid entry, try again");
        }
        return selection;
    }

    private static void setWeeklyBonus(Player player, Scanner scanner) {
        say("Enter 1 for over/yes, 0 for under/no");
        int selection;
        while (true) {
            selection = getInput(scanner);
            if (selection == 1 || selection == 0) { break; }
            say("Invalid entry, try again");
        }
        player.setWeeklyBonus(selection == 1);
    }

    private static void applyWeeklyBonus(ArrayList<Player> players, boolean over) {
        for (Player player : players) {
            if (player.getWeeklyBonus() == over) {
                say("Bonus hit for " + player.getName());
                player.setScore(25);
            }
        }
    }

    private static int getInput(Scanner scanner) {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                say("Entry is not a number, try again");
            }
        }
    }

    private static boolean askYesNo(Scanner scanner, String prompt) {
        say(prompt);
        String response = scanner.nextLine().trim().toLowerCase();
        return response.startsWith("y");
    }

    private static void checkForKisses(Scoreboard scoreboard, ArrayList<Player> players) {
        for (Player player : players) {
            if (player.getKisses() == scoreboard.getKisses()) {
                say(player.getName() + " guessed the correct number of kisses!");
                player.setScore(50);
            }
        }
    }

    private static void setPlayerKisses(Player player, Scanner scanner) {
        say("Enter kiss guess for " + player.getName());
        int selection;
        while (true) {
            selection = getInput(scanner);
            if (selection > 0) { break; }
            say("Invalid entry, try again");
        }
        player.setKisses(selection);
    }

    private static void handleEnterFinalFour(Scanner scanner, ArrayList<Player> players, HashMap<Integer, Contestant> contestants) {
        printPlayerMenu(players);
        Player player = getPlayer(scanner, players);
        say(player.toString());
        for (int i = 0; i < 4; i++) {
            printContestantMenu(contestants);
            Contestant contestant = getContestant(scanner, contestants);
            say(contestant.toString());
            player.addFF(contestant);
        }
    }

    private static void handleWeeklySelections(Scanner scanner, ArrayList<Player> players, HashMap<Integer, Contestant> contestants) {
        for (Player player : players) {
            say("Making selections for " + player.getName());
            player.clearWC();
            for (int i = 0; i < 2; i++) {
                say(player.toString());
                printContestantMenu(contestants);
                Contestant contestant = getContestant(scanner, contestants);
                say(contestant.toString());
                player.addWC(contestant);
            }
            setPlayerKisses(player, scanner);
            setWeeklyBonus(player, scanner);
        }
    }

    private static void handleSetWinner(Scanner scanner, ArrayList<Player> players, HashMap<Integer, Contestant> contestants) {
        printPlayerMenu(players);
        Player player = getPlayer(scanner, players);
        say(player.toString());
        printContestantMenu(contestants);
        Contestant contestant = getContestant(scanner, contestants);
        say(contestant.toString());
        player.setWinner(contestant);
    }

    private static void handleEnterScore(Scanner scanner, ArrayList<Player> players, HashMap<Integer, Contestant> contestants, Scoreboard scoreboard) {
        printContestantMenu(contestants);
        Contestant contestant = getContestant(scanner, contestants);
        printScoringMenu();
        int scoringPlay = getScoringPlay(scanner);
        int score = scoreboard.getScore(scoringPlay);
        updatePlayers(contestant, players, score, scoringPlay);
        sortByScore(players);
    }

    private static void handleGroupDate(Scanner scanner, ArrayList<Player> players, HashMap<Integer, Contestant> contestants, Scoreboard scoreboard) {
        while (true) {
            say("Select contestants who are going on the group date");
            printContestantMenu(contestants);
            Contestant contestant = getContestant(scanner, contestants);
            int score = scoreboard.getScore(14);
            updatePlayers(contestant, players, score, 14);
            sortByScore(players);
            if (!askYesNo(scanner, "Continue? (Y/N)")) { break; }
        }
    }

    private static void handleRoseCeremony(Scanner scanner, ArrayList<Player> players, HashMap<Integer, Contestant> contestants, Scoreboard scoreboard) {
        while (true) {
            say("Select contestants who got a rose");
            printContestantMenu(contestants);
            Contestant contestant = getContestant(scanner, contestants);
            contestant.setRose(true);
            int score = scoreboard.getScore(13);
            updatePlayers(contestant, players, score, 13);
            sortByScore(players);
            if (!askYesNo(scanner, "Continue? (Y/N)")) { break; }
        }

        for (Contestant contestant : contestants.values()) {
            if (!contestant.getRose()) {
                say(contestant.getName() + " did not receive a rose and is eliminated");
                contestant.eliminate();
            }
        }

        for (Contestant contestant : contestants.values()) {
            contestant.setRose(false);
        }
    }

    private static void handleEliminate(Scanner scanner, HashMap<Integer, Contestant> contestants) {
        printContestantMenu(contestants);
        Contestant contestant = getContestant(scanner, contestants);
        if (askYesNo(scanner, "Eliminate " + contestant.getName() + "? (Y/N)")) {
            contestant.eliminate();
        }
    }

    public static void main(String[] args) {
        File playerFile = new File("Players.txt");
        File contestantFile = new File("contestants.txt");
        Scanner input = new Scanner(System.in);

        ArrayList<Player> players = new ArrayList<>();
        HashMap<Integer, Contestant> contestants = new HashMap<>();

        loadContestants(contestants, contestantFile);
        loadPlayers(players, playerFile, contestants);

        sortByScore(players);
        Scoreboard scoreboard = new Scoreboard(players);

        boolean running = true;
        while (running) {
            say(scoreboard.toString());
            say("Kisses = " + scoreboard.getKisses());
            printMainMenu();
            int choice = getInput(input);

            switch (choice) {
                case 1:  handleEnterFinalFour(input, players, contestants);             break;
                case 2:  handleWeeklySelections(input, players, contestants);           break;
                case 3:  handleSetWinner(input, players, contestants);                  break;
                case 4:  handleEnterScore(input, players, contestants, scoreboard);     break;
                case 5:  handleGroupDate(input, players, contestants, scoreboard);      break;
                case 6:  handleRoseCeremony(input, players, contestants, scoreboard);   break;
                case 7:  applyWeeklyBonus(players, true);                               break;
                case 8:  applyWeeklyBonus(players, false);                              break;
                case 9:  handleEliminate(input, contestants);                           break;
                case 10: printPlayerMenu(players);                                      break;
                case 11: printContestantMenu(contestants);                              break;
                case 12: checkForKisses(scoreboard, players);                           break;
                case 13: say("Thanks for playing!"); running = false;                   break;
                default: say("Invalid entry");                                          break;
            }
        }

        savePlayers(playerFile, players);
        saveContestants(contestantFile, contestants);
    }
}
